package in.thebuddies.api.call;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.billing.CoinWalletService;
import in.thebuddies.api.billing.PlanEntitlements;
import in.thebuddies.api.booking.Booking;
import in.thebuddies.api.booking.BookingService;
import in.thebuddies.api.booking.BookingStatus;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import in.thebuddies.api.social.ModerationReport;
import in.thebuddies.api.social.ModerationReportRepository;
import in.thebuddies.api.trust.ContactLeakDetector;
import in.thebuddies.api.trust.ContentKeywordFilter;
import in.thebuddies.api.trust.FeatureFlagService;
import lombok.RequiredArgsConstructor;

/**
 * Booking-scoped LiveKit rooms + safety hooks (P03).
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class CallService {

	private static final Pattern CRISIS = Pattern.compile(
		"(?i)\\b(kill myself|suicide|self[- ]?harm|want to die|end my life)\\b");

	private final BookingService bookings;
	private final UserAccountRepository users;
	private final CallAuditEventRepository audits;
	private final ModerationReportRepository reports;
	private final LiveKitTokenIssuer tokens;
	private final CoinWalletService coins;
	private final FeatureFlagService flags;
	private final ContentKeywordFilter keywords;

	@Value("${app.livekit.room-grace-minutes:15}")
	private long graceMinutes;

	@Value("${app.livekit.recording-enabled:false}")
	private boolean recordingEnabled;

	@Transactional
	public Map<String, Object> issueToken(UUID userId, UUID bookingId, CallMode mode) {
		flags.assertNotMaintenance();
		if (mode == CallMode.VIDEO) {
			flags.assertEnabled("VIDEO_CALLS", "Video calls temporarily disabled");
		}
		Booking booking = bookings.requireParticipant(userId, bookingId);
		assertCallAllowed(booking, mode);
		UserAccount me = requireVerified(userId);
		UserAccount other = requireVerified(otherParty(booking, userId));
		assertModeAllowed(me, mode);
		assertModeAllowed(other, mode);

		PlanEntitlements plan = PlanEntitlements.from(me.getSubscriptionTier());
		int freeMins = mode == CallMode.VIDEO ? plan.videoFreeMinutesPerDay() : plan.voiceFreeMinutesPerDay();
		int cost = mode == CallMode.VIDEO ? CoinWalletService.VIDEO_15_MIN_COINS : CoinWalletService.VOICE_15_MIN_COINS;
		boolean billable = freeMins <= 0;
		if (billable) {
			coins.debit(userId, cost, "CALL", mode.name() + " 15-min block (after free quota)", bookingId);
		}

		String room = roomName(bookingId);
		boolean publishVideo = mode == CallMode.VIDEO;
		String jwt = tokens.issue(room, userId, me.getDisplayName(), publishVideo);
		audit(bookingId, userId, "TOKEN_ISSUED", mode, null);

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("token", jwt);
		out.put("url", tokens.url());
		out.put("roomName", room);
		out.put("mode", mode.name());
		out.put("recordingEnabled", recordingEnabled);
		out.put("recordingConsentRequired", true);
		out.put("platonicBanner", "Platonic only — gym, study, café hangouts. Not dating-for-hire.");
		out.put("contactShareBanner", ContactLeakDetector.userWarning());
		out.put("nsfwBanner",
			"No nude or sexual video/voice. Clothes on. Report ends the call. AI NSFW scan comes later — report now.");
		out.put("safetyRules", Map.of(
			"noPhone", true,
			"noEmail", true,
			"noSocialHandles", true,
			"noUpiOrPayOutside", true,
			"noNudityOrSexualContent", true,
			"reportEndsCall", true,
			"aiNsfwScan", "later"));
		out.put("crisisLinks", crisisLinks());
		out.put("roomClosesAt", booking.getEndsAt().plus(graceMinutes, ChronoUnit.MINUTES).toString());
		out.put("audioOnlyFallback", mode == CallMode.VIDEO);
		out.put("metering", Map.of(
			"billable", billable,
			"freeMinutesPerDay", freeMins,
			"coinsCharged", billable ? cost : 0,
			"priceMatrix", Map.of(
				"voicePer15Min", CoinWalletService.VOICE_15_MIN_COINS,
				"videoPer15Min", CoinWalletService.VIDEO_15_MIN_COINS)));
		out.put("provider", "LIVEKIT");
		return out;
	}

	@Transactional
	public Map<String, String> recordEvent(UUID userId, UUID bookingId, String eventType, CallMode mode, String detail) {
		bookings.requireParticipant(userId, bookingId);
		String type = eventType == null ? "" : eventType.trim().toUpperCase(Locale.ROOT);
		if (!List.of("JOIN", "LEAVE", "RECONNECT", "MUTE", "CAMERA_OFF", "IN_CALL_TEXT").contains(type)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid call event");
		}
		Map<String, String> out = new LinkedHashMap<>();
		String safeDetail = detail;
		if (detail != null && !detail.isBlank()) {
			if (keywords.isNsfwPressure(detail) || keywords.isSolicitation(detail)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Blocked — sexual / nude talk isn’t allowed on calls. Report if the other person pushes.");
			}
			if (ContactLeakDetector.containsLeak(detail)) {
				safeDetail = ContactLeakDetector.mask(detail);
				out.put("contactShareRestricted", "true");
				out.put("warning", ContactLeakDetector.userWarning());
				audit(bookingId, userId, "CONTACT_LEAK_WARN", mode == null ? CallMode.VOICE : mode, safeDetail);
			}
		}
		boolean crisis = detail != null && CRISIS.matcher(detail).find();
		audit(bookingId, userId, type, mode == null ? CallMode.VOICE : mode, safeDetail);
		out.put("status", "ok");
		if (crisis) {
			out.put("crisisSoftFlag", "true");
			out.put("teleManas", "https://telemanas.mohfw.gov.in/");
			out.put("iCall", "https://icallhelpline.org/");
		}
		return out;
	}

	@Transactional
	public Map<String, Object> reportAndEnd(
		UUID reporterId,
		UUID bookingId,
		String reason,
		String details,
		CallMode mode) {
		Booking booking = bookings.requireParticipant(reporterId, bookingId);
		UUID target = otherParty(booking, reporterId);
		String normalized = reason == null || reason.isBlank() ? "CALL_SAFETY" : reason.trim().toUpperCase(Locale.ROOT);
		if (!List.of(
			"CALL_SAFETY",
			"NSFW_NUDITY",
			"SEXUAL_PRESSURE",
			"CONTACT_SHARE",
			"HARASSMENT",
			"OTHER").contains(normalized)) {
			normalized = "CALL_SAFETY";
		}
		ModerationReport r = new ModerationReport();
		r.setReporterId(reporterId);
		r.setTargetUserId(target);
		r.setBookingId(bookingId);
		r.setReason(normalized);
		r.setDetails(details);
		r.setCreatedAt(Instant.now());
		reports.save(r);
		audit(bookingId, reporterId, "REPORT_END", mode == null ? CallMode.VOICE : mode,
			normalized + ":" + (r.getId() == null ? "" : r.getId()));
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("status", "reported_and_ended");
		out.put("reportId", r.getId().toString());
		out.put("endCall", true);
		out.put("reason", normalized);
		return out;
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> auditTrail(UUID userId, UUID bookingId) {
		bookings.requireParticipant(userId, bookingId);
		return audits.findByBookingIdOrderByCreatedAtAsc(bookingId).stream()
			.map(e -> {
				Map<String, Object> m = new LinkedHashMap<>();
				m.put("id", e.getId().toString());
				m.put("userId", e.getUserId().toString());
				m.put("eventType", e.getEventType());
				m.put("callMode", e.getCallMode());
				m.put("createdAt", e.getCreatedAt().toString());
				return m;
			})
			.toList();
	}

	private void assertCallAllowed(Booking booking, CallMode mode) {
		if (booking.getStatus() != BookingStatus.ACCEPTED && booking.getStatus() != BookingStatus.IN_PROGRESS) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Calls only for ACCEPTED/IN_PROGRESS bookings");
		}
		Instant close = booking.getEndsAt().plus(graceMinutes, ChronoUnit.MINUTES);
		if (Instant.now().isAfter(close)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Room closed after booking end + grace");
		}
		if (mode == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "mode required");
		}
	}

	private void assertModeAllowed(UserAccount account, CallMode mode) {
		String offered = account.getModesOffered() == null ? "CHAT" : account.getModesOffered().toUpperCase(Locale.ROOT);
		if ("CHAT".equals(offered)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is chat-only — cannot join voice/video");
		}
		if (mode == CallMode.VOICE && !(offered.equals("VOICE") || offered.equals("VIDEO") || offered.equals("ALL"))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Voice not offered on profile");
		}
		if (mode == CallMode.VIDEO && !(offered.equals("VIDEO") || offered.equals("ALL"))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Video not offered on profile — try audio-only");
		}
	}

	private UserAccount requireVerified(UUID id) {
		UserAccount u = users.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		if (u.getStatus() != ProfileStatus.VERIFIED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only verified users can join calls");
		}
		return u;
	}

	private static UUID otherParty(Booking b, UUID me) {
		return me.equals(b.getSeekerId()) ? b.getCompanionId() : b.getSeekerId();
	}

	private static String roomName(UUID bookingId) {
		return "booking-" + bookingId;
	}

	private void audit(UUID bookingId, UUID userId, String type, CallMode mode, String detail) {
		CallAuditEvent e = new CallAuditEvent();
		e.setBookingId(bookingId);
		e.setUserId(userId);
		e.setEventType(type);
		e.setCallMode(mode.name());
		e.setDetail(detail);
		e.setCreatedAt(Instant.now());
		audits.save(e);
	}

	private static List<Map<String, String>> crisisLinks() {
		return List.of(
			Map.of("name", "Tele-MANAS", "url", "https://telemanas.mohfw.gov.in/", "phone", "14416"),
			Map.of("name", "iCall", "url", "https://icallhelpline.org/", "phone", "9152987821"));
	}
}

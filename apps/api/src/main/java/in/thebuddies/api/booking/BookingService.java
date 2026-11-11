package in.thebuddies.api.booking;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.billing.CoinWalletService;
import in.thebuddies.api.billing.PlanEntitlements;
import in.thebuddies.api.catalog.ActivityWhitelist;
import in.thebuddies.api.nearby.GeoMath;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.offline.MeetupVenueType;
import in.thebuddies.api.offline.OfflineRules;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import in.thebuddies.api.social.UserBlockRepository;
import in.thebuddies.api.trust.FeatureFlagService;
import lombok.RequiredArgsConstructor;

/**
 * Booking request lifecycle — online-first, credits stub, no Razorpay.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class BookingService {

	private static final int MAX_PER_DAY = 3;
	private static final int MAX_HOURS_PER_WEEK = 20;
	private static final Set<Integer> DURATIONS = Set.of(1, 2, 3);
	private static final List<BookingStatus> ACTIVE = List.of(
		BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.IN_PROGRESS);

	private final BookingRepository bookings;
	private final UserAccountRepository users;
	private final UserBlockRepository blocks;
	private final NotificationService notifications;
	private final OfflineRules offlineRules;
	private final CoinWalletService coins;
	private final FeatureFlagService flags;

	public Map<String, Object> toView(Booking b) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", b.getId().toString());
		m.put("seekerId", b.getSeekerId().toString());
		m.put("companionId", b.getCompanionId().toString());
		m.put("activity", b.getActivity());
		m.put("status", b.getStatus().name());
		m.put("mode", b.getMode());
		m.put("durationHours", b.getDurationHours());
		m.put("startsAt", b.getStartsAt().toString());
		m.put("endsAt", b.getEndsAt().toString());
		m.put("notes", nullToEmpty(b.getNotes()));
		m.put("dressCode", nullToEmpty(b.getDressCode()));
		m.put("dietaryNotes", nullToEmpty(b.getDietaryNotes()));
		m.put("fitnessNotes", nullToEmpty(b.getFitnessNotes()));
		m.put("whoPays", b.getWhoPays());
		m.put("waiveFee", b.isWaiveFee());
		m.put("sameDayHonest", b.isSameDayHonest());
		m.put("platonicAck", b.isPlatonicAck());
		m.put("acceptDeadline", b.getAcceptDeadline() == null ? "" : b.getAcceptDeadline().toString());
		m.put("cancelReason", nullToEmpty(b.getCancelReason()));
		m.put("cancelCreditPercent", b.getCancelCreditPercent() == null ? 0 : b.getCancelCreditPercent());
		m.put("endEarlyReason", nullToEmpty(b.getEndEarlyReason()));
		m.put("rescheduleUsed", b.isRescheduleUsed());
		m.put("rescheduleStartsAt", b.getRescheduleStartsAt() == null ? "" : b.getRescheduleStartsAt().toString());
		m.put("overtimeMinutes", b.getOvertimeMinutes() == null ? 0 : b.getOvertimeMinutes());
		m.put("overtimeAccepted", b.isOvertimeAccepted());
		m.put("meetupVenueType", nullToEmpty(b.getMeetupVenueType()));
		m.put("meetupName", nullToEmpty(b.getMeetupName()));
		m.put("meetupLat", b.getMeetupLat());
		m.put("meetupLng", b.getMeetupLng());
		m.put("checkInAt", b.getCheckInAt() == null ? "" : b.getCheckInAt().toString());
		m.put("checkOutAt", b.getCheckOutAt() == null ? "" : b.getCheckOutAt().toString());
		m.put("seekerCheckoutAt", b.getSeekerCheckoutAt() == null ? "" : b.getSeekerCheckoutAt().toString());
		m.put("companionCheckoutAt", b.getCompanionCheckoutAt() == null ? "" : b.getCompanionCheckoutAt().toString());
		m.put("amountPaise", b.getAmountPaise() == null ? 0 : b.getAmountPaise());
		m.put("currency", b.getCurrency() == null ? "INR" : b.getCurrency());
		m.put("paymentRequired", b.isPaymentRequired());
		m.put("shareTripConsent", b.isShareTripConsent());
		m.put("firstMeet", b.isFirstMeet());
		m.put("bufferMinutes", b.getBufferMinutes());
		m.put("createdAt", b.getCreatedAt().toString());
		return m;
	}

	@Transactional
	public Booking request(UUID seekerId, CreateCommand cmd) {
		if (!cmd.platonicAck()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Platonic-only interstitial must be acknowledged");
		}
		UserAccount seeker = requireVerified(seekerId);
		UserAccount companion = requireVerified(cmd.companionId());
		if (seeker.isSuspended() || seeker.getDeletedAt() != null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account suspended or deleted");
		}
		if (companion.isSuspended() || companion.isShadowBanned()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Companion unavailable");
		}
		if (!companion.isCompanionEnabled()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not an active companion");
		}
		if (seekerId.equals(cmd.companionId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot book yourself");
		}
		assertNotBlocked(seekerId, cmd.companionId());
		if (seeker.isSafetyHold() && (seeker.getIdDocumentKey() == null || seeker.getIdDocumentKey().isBlank())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Safety hold — ID required before booking");
		}
		String activity = ActivityWhitelist.normalizeCsv(cmd.activity());
		if (activity.contains(",")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pick one activity code");
		}
		if (!DURATIONS.contains(cmd.durationHours())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationHours must be 1, 2, or 3");
		}
		Instant startsAt = Instant.parse(cmd.startsAt());
		Instant endsAt = startsAt.plus(cmd.durationHours(), ChronoUnit.HOURS);
		if (startsAt.isBefore(Instant.now().minus(5, ChronoUnit.MINUTES))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startsAt must be in the future");
		}
		PlanEntitlements seekerPlan = PlanEntitlements.from(seeker.getSubscriptionTier());
		long open = bookings.countBySeekerAndStatuses(seekerId, ACTIVE);
		if (open >= seekerPlan.maxOpenBookings()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Max open requests for " + seekerPlan.name() + " (" + seekerPlan.maxOpenBookings() + ") reached");
		}
		PlanEntitlements companionPlan = PlanEntitlements.from(companion.getSubscriptionTier());
		boolean instant = Boolean.TRUE.equals(cmd.instantBook());
		if (instant && (!seekerPlan.instantBook() || !companionPlan.instantBook())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
				"Instant Book requires Diamond+ for seeker and companion");
		}
		int buffer = cmd.bufferMinutes() == null ? 30 : Math.max(0, Math.min(120, cmd.bufferMinutes()));
		Instant bufferedStart = startsAt.minus(buffer, ChronoUnit.MINUTES);
		Instant bufferedEnd = endsAt.plus(buffer, ChronoUnit.MINUTES);
		if (bookings.countOverlapping(cmd.companionId(), bufferedStart, bufferedEnd, ACTIVE) > 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Companion has overlapping booking (incl. buffer)");
		}
		String mode = cmd.mode() == null || cmd.mode().isBlank() ? "ONLINE" : cmd.mode().toUpperCase(Locale.ROOT);
		if ("OFFLINE".equals(mode)) {
			flags.assertEnabled("OFFLINE_MEETS", "Offline meets temporarily disabled");
			if (companion.isVacationPause()) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Companion is on vacation / pause");
			}
			offlineRules.assertOfflineBookingAllowed(seeker, companion, startsAt, cmd.durationHours());
		}
		Instant dayStart = startsAt.atZone(ZoneOffset.UTC).toLocalDate().atStartOfDay().toInstant(ZoneOffset.UTC);
		Instant dayEnd = dayStart.plus(1, ChronoUnit.DAYS);
		if (bookings.countCompanionDay(cmd.companionId(), dayStart, dayEnd, ACTIVE) >= MAX_PER_DAY) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Companion max bookings/day reached — join waitlist");
		}
		Instant weekStart = dayStart.minus(6, ChronoUnit.DAYS);
		int weekHours = bookings.findByCompanionIdOrderByCreatedAtDesc(cmd.companionId()).stream()
			.filter(x -> ACTIVE.contains(x.getStatus()))
			.filter(x -> !x.getStartsAt().isBefore(weekStart) && x.getStartsAt().isBefore(dayEnd))
			.mapToInt(Booking::getDurationHours)
			.sum();
		if (weekHours + cmd.durationHours() > MAX_HOURS_PER_WEEK) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Companion soft max hours/week reached");
		}
		Booking b = new Booking();
		b.setSeekerId(seekerId);
		b.setCompanionId(cmd.companionId());
		b.setActivity(activity);
		b.setStatus(instant ? BookingStatus.ACCEPTED : BookingStatus.PENDING);
		b.setMode(mode);
		b.setDurationHours(cmd.durationHours());
		b.setStartsAt(startsAt);
		b.setEndsAt(endsAt);
		b.setNotes(cmd.notes());
		b.setDressCode(cmd.dressCode());
		b.setDietaryNotes(cmd.dietaryNotes());
		b.setFitnessNotes(cmd.fitnessNotes());
		String whoPays = cmd.whoPays() == null || cmd.whoPays().isBlank() ? "EACH_OWN" : cmd.whoPays();
		if ("DINNER_PUBLIC".equals(activity) && (cmd.whoPays() == null || cmd.whoPays().isBlank())) {
			whoPays = "EACH_OWN";
		}
		b.setWhoPays(whoPays);
		b.setWaiveFee(Boolean.TRUE.equals(cmd.waiveFee()));
		boolean sameDay = Duration.between(Instant.now(), startsAt).toHours() < 24;
		b.setSameDayHonest(sameDay);
		b.setPlatonicAck(true);
		b.setBufferMinutes(buffer);
		if ("OFFLINE".equals(mode)) {
			b.setMeetupVenueType(MeetupVenueType.requirePublic(cmd.meetupVenueType()));
			b.setMeetupName(cmd.meetupName());
			if (cmd.meetupLat() == null || cmd.meetupLng() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Offline meetup pin lat/lng required");
			}
			double[] pin = GeoMath.approxPin(cmd.meetupLat(), cmd.meetupLng());
			b.setMeetupLat(pin[0]);
			b.setMeetupLng(pin[1]);
			b.setMeetupPhotoKey(cmd.meetupPhotoKey());
			b.setFirstMeet(offlineRules.isFirstMeet(seeker, companion));
		}
		b.setAcceptDeadline(Instant.now().plus(2, ChronoUnit.HOURS));
		b.setCreatedAt(Instant.now());
		b.setUpdatedAt(Instant.now());
		b = bookings.save(b);
		coins.holdForBooking(seekerId, b.getId());

		if (instant) {
			notifications.notifyUser(
				cmd.companionId(),
				"BOOKING_INSTANT",
				"Instant Book confirmed",
				"Diamond Instant Book · " + activity + " starting " + startsAt,
				b.getId());
			notifications.notifyUser(
				seekerId,
				"BOOKING_INSTANT",
				"Instant Book confirmed",
				"Your Instant Book is accepted · " + activity,
				b.getId());
		} else {
			notifications.notifyUser(
				cmd.companionId(),
				"BOOKING_REQUEST",
				"New booking request",
				"A seeker requested " + activity + " starting " + startsAt,
				b.getId());
		}
		return b;
	}

	@Transactional
	public Booking accept(UUID companionId, UUID bookingId) {
		Booking b = requireParticipantCompanion(companionId, bookingId);
		if (b.getStatus() != BookingStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not pending");
		}
		b.setStatus(BookingStatus.ACCEPTED);
		b.setUpdatedAt(Instant.now());
		bookings.save(b);
		notifications.notifyUser(b.getSeekerId(), "BOOKING_ACCEPTED", "Booking accepted", "Your request was accepted", b.getId());
		return b;
	}

	@Transactional
	public Booking decline(UUID companionId, UUID bookingId) {
		Booking b = requireParticipantCompanion(companionId, bookingId);
		if (b.getStatus() != BookingStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not pending");
		}
		b.setStatus(BookingStatus.DECLINED);
		b.setUpdatedAt(Instant.now());
		bookings.save(b);
		refundCredit(b.getSeekerId(), 1);
		notifications.notifyUser(b.getSeekerId(), "BOOKING_DECLINED", "Booking declined", "Companion declined — try alternates", b.getId());
		return b;
	}

	@Transactional
	public Booking cancel(UUID actorId, UUID bookingId, String reason, boolean safety) {
		return cancel(actorId, bookingId, reason, safety, false, false, false);
	}

	@Transactional
	public Booking cancel(
		UUID actorId,
		UUID bookingId,
		String reason,
		boolean safety,
		boolean forceMajeure,
		boolean illness,
		boolean compassion) {
		Booking b = requireParticipant(actorId, bookingId);
		if (b.getStatus() == BookingStatus.COMPLETED || b.getStatus() == BookingStatus.CANCELLED) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel");
		}
		boolean soft = safety || forceMajeure || illness || compassion;
		int creditPercent = cancelCreditPercent(b.getStartsAt(), soft);
		b.setStatus(BookingStatus.CANCELLED);
		b.setCancelReason(reason);
		b.setCancelCreditPercent(creditPercent);
		b.setForceMajeure(forceMajeure);
		b.setIllnessCancel(illness);
		b.setCompassionCancel(compassion);
		b.setUpdatedAt(Instant.now());
		bookings.save(b);
		if (creditPercent > 0) {
			refundCredit(b.getSeekerId(), creditPercent >= 100 ? 1 : 0);
		}
		UUID other = actorId.equals(b.getSeekerId()) ? b.getCompanionId() : b.getSeekerId();
		notifications.notifyUser(other, "BOOKING_CANCELLED", "Booking cancelled", reason == null ? "Cancelled" : reason, b.getId());
		return b;
	}

	@Transactional
	public Booking start(UUID actorId, UUID bookingId) {
		Booking b = requireParticipant(actorId, bookingId);
		if (b.getStatus() != BookingStatus.ACCEPTED) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Must be accepted");
		}
		b.setStatus(BookingStatus.IN_PROGRESS);
		b.setUpdatedAt(Instant.now());
		return bookings.save(b);
	}

	@Transactional
	public Booking complete(UUID actorId, UUID bookingId) {
		Booking b = requireParticipant(actorId, bookingId);
		if (b.getStatus() != BookingStatus.IN_PROGRESS && b.getStatus() != BookingStatus.ACCEPTED) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
		}
		b.setStatus(BookingStatus.COMPLETED);
		b.setUpdatedAt(Instant.now());
		bookings.save(b);
		bumpCompleted(b.getSeekerId());
		bumpCompleted(b.getCompanionId());
		coins.maybeReferralReward(b.getSeekerId());
		return b;
	}

	@Transactional
	public Booking endEarly(UUID actorId, UUID bookingId, String reason) {
		Booking b = requireParticipant(actorId, bookingId);
		b.setEndEarlyReason(reason);
		b.setStatus(BookingStatus.COMPLETED);
		b.setUpdatedAt(Instant.now());
		return bookings.save(b);
	}

	@Transactional
	public Booking markNoShow(UUID reporterId, UUID bookingId, String against) {
		Booking b = requireParticipant(reporterId, bookingId);
		b.setStatus(BookingStatus.NO_SHOW);
		b.setCancelReason("NO_SHOW:" + against);
		b.setUpdatedAt(Instant.now());
		bookings.save(b);
		if ("COMPANION".equalsIgnoreCase(against)) {
			strikeCompanion(b.getCompanionId());
			refundCredit(b.getSeekerId(), 1);
		} else {
			strikeSeeker(b.getSeekerId());
			// companion gets credit stub already held
		}
		return b;
	}

	@Transactional
	public Booking proposeReschedule(UUID actorId, UUID bookingId, String newStartsAt, boolean rainCheck) {
		Booking b = requireParticipant(actorId, bookingId);
		if (b.isRescheduleUsed() && !rainCheck) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reschedule already used");
		}
		if (rainCheck && b.isRainCheckUsed()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rain check already used");
		}
		Instant starts = Instant.parse(newStartsAt);
		b.setRescheduleProposedAt(Instant.now());
		b.setRescheduleStartsAt(starts);
		b.setRescheduleBy(actorId);
		if (rainCheck) {
			b.setRainCheckUsed(true);
		}
		b.setUpdatedAt(Instant.now());
		return bookings.save(b);
	}

	@Transactional
	public Booking acceptReschedule(UUID actorId, UUID bookingId) {
		Booking b = requireParticipant(actorId, bookingId);
		if (b.getRescheduleStartsAt() == null || actorId.equals(b.getRescheduleBy())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No pending reschedule for you");
		}
		Instant starts = b.getRescheduleStartsAt();
		b.setStartsAt(starts);
		b.setEndsAt(starts.plus(b.getDurationHours(), ChronoUnit.HOURS));
		b.setRescheduleUsed(true);
		b.setRescheduleProposedAt(null);
		b.setRescheduleStartsAt(null);
		b.setRescheduleBy(null);
		b.setUpdatedAt(Instant.now());
		return bookings.save(b);
	}

	@Transactional
	public Booking proposeOvertime(UUID actorId, UUID bookingId, int minutes) {
		Booking b = requireParticipant(actorId, bookingId);
		if (minutes != 30 && minutes != 60) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Overtime 30 or 60 only");
		}
		b.setOvertimeMinutes(minutes);
		b.setOvertimeAccepted(false);
		b.setUpdatedAt(Instant.now());
		return bookings.save(b);
	}

	@Transactional
	public Booking acceptOvertime(UUID actorId, UUID bookingId) {
		Booking b = requireParticipant(actorId, bookingId);
		if (b.getOvertimeMinutes() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No overtime proposed");
		}
		b.setOvertimeAccepted(true);
		b.setEndsAt(b.getEndsAt().plus(b.getOvertimeMinutes(), ChronoUnit.MINUTES));
		b.setUpdatedAt(Instant.now());
		return bookings.save(b);
	}

	@Transactional(readOnly = true)
	public List<Booking> listForUser(UUID userId) {
		List<Booking> out = new ArrayList<>();
		out.addAll(bookings.findTop100BySeekerIdOrderByCreatedAtDesc(userId));
		out.addAll(bookings.findTop100ByCompanionIdOrderByCreatedAtDesc(userId));
		return out;
	}

	@Transactional(readOnly = true)
	public Booking requireParticipant(UUID userId, UUID bookingId) {
		Booking b = bookings.findById(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
		if (!userId.equals(b.getSeekerId()) && !userId.equals(b.getCompanionId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a booking participant");
		}
		return b;
	}

	@Transactional
	public void expirePending() {
		List<Booking> expired = bookings.findByStatusAndAcceptDeadlineBefore(BookingStatus.PENDING, Instant.now());
		for (Booking b : expired) {
			b.setStatus(BookingStatus.CANCELLED);
			b.setCancelReason("Accept SLA timeout (2h)");
			b.setCancelCreditPercent(100);
			b.setUpdatedAt(Instant.now());
			refundCredit(b.getSeekerId(), 1);
			notifications.notifyUser(b.getSeekerId(), "BOOKING_SLA", "Request timed out", "Companion did not respond in 2h — try alternates", b.getId());
		}
		bookings.saveAll(expired);
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> suggestAlternates(UUID companionId, String activity) {
		String act = activity == null ? "" : activity;
		return users.findTop50ByStatusAndCompanionEnabledTrueAndGhostModeFalseAndIdNotOrderByCreatedAtDesc(
				ProfileStatus.VERIFIED, companionId)
			.stream()
			.filter(u -> u.getDeletedAt() == null && !u.isSuspended() && !u.isShadowBanned())
			.filter(u -> u.getActivities() != null && u.getActivities().contains(act))
			.limit(3)
			.map(u -> Map.<String, Object>of(
				"id", u.getId().toString(),
				"displayName", u.getDisplayName() == null ? "" : u.getDisplayName(),
				"city", u.getCity() == null ? "" : u.getCity(),
				"activities", u.getActivities() == null ? "" : u.getActivities()))
			.toList();
	}

	private Booking requireParticipantCompanion(UUID companionId, UUID bookingId) {
		Booking b = requireParticipant(companionId, bookingId);
		if (!companionId.equals(b.getCompanionId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Companion only");
		}
		return b;
	}

	private UserAccount requireVerified(UUID id) {
		UserAccount u = users.findById(id)
			.filter(a -> a.getStatus() != ProfileStatus.DELETED)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		if (u.getStatus() != ProfileStatus.VERIFIED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only verified users can book");
		}
		return u;
	}

	private void assertNotBlocked(UUID a, UUID b) {
		if (blocks.existsByBlockerIdAndBlockedId(a, b) || blocks.existsByBlockerIdAndBlockedId(b, a)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Users are blocked");
		}
	}

	private static int cancelCreditPercent(Instant startsAt, boolean safety) {
		if (safety) {
			return 100;
		}
		long hours = Duration.between(Instant.now(), startsAt).toHours();
		if (hours >= 12) {
			return 100;
		}
		if (hours >= 3) {
			return 50;
		}
		return 0;
	}

	private void refundCredit(UUID seekerId, int amount) {
		if (amount <= 0) {
			return;
		}
		coins.releaseHold(seekerId, null, "Booking credit release");
	}

	private void strikeCompanion(UUID id) {
		users.findById(id).ifPresent(u -> {
			u.setCompanionStrikes(u.getCompanionStrikes() + 1);
			if (u.getCompanionStrikes() >= 3) {
				u.setSuspended(true);
				u.setSuspendReason("3 companion no-show strikes");
				u.setCompanionEnabled(false);
				notifications.notifyUser(id, "SUSPEND", "Suspended after 3 strikes",
					"One ban appeal available via /api/v1/trust/ban-appeals", null);
			}
			users.save(u);
		});
	}

	private void strikeSeeker(UUID id) {
		users.findById(id).ifPresent(u -> {
			u.setSeekerStrikes(u.getSeekerStrikes() + 1);
			if (u.getSeekerStrikes() >= 3) {
				u.setSuspended(true);
				u.setSuspendReason("3 seeker no-show strikes");
				notifications.notifyUser(id, "SUSPEND", "Suspended after 3 strikes",
					"One ban appeal available via /api/v1/trust/ban-appeals", null);
			}
			users.save(u);
		});
	}

	private void bumpCompleted(UUID id) {
		users.findById(id).ifPresent(u -> {
			u.setBookingsCompleted(u.getBookingsCompleted() + 1);
			users.save(u);
		});
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	public record CreateCommand(
		UUID companionId,
		String activity,
		String startsAt,
		int durationHours,
		String mode,
		String notes,
		String dressCode,
		String dietaryNotes,
		String fitnessNotes,
		String whoPays,
		Boolean waiveFee,
		boolean platonicAck,
		String meetupVenueType,
		String meetupName,
		Double meetupLat,
		Double meetupLng,
		String meetupPhotoKey,
		Integer bufferMinutes,
		Boolean instantBook) {
	}
}

package in.thebuddies.api.offline;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.booking.Booking;
import in.thebuddies.api.booking.BookingService;
import in.thebuddies.api.booking.BookingStatus;
import in.thebuddies.api.identity.OtpMailer;
import in.thebuddies.api.nearby.GeoMath;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.pay.EscrowService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * Check-in, share-trip, SOS for offline public meetups.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class OfflineSafetyService {

	private final BookingService bookings;
	private final UserAccountRepository users;
	private final TrustedContactRepository contacts;
	private final SosAlertRepository sos;
	private final NotificationService notifications;
	private final OtpMailer mailer;
	private final EscrowService escrow;

	@Transactional
	public Map<String, Object> checkIn(UUID userId, UUID bookingId, Double lat, Double lng) {
		Booking b = bookings.requireParticipant(userId, bookingId);
		requireOffline(b);
		if (b.getStatus() != BookingStatus.ACCEPTED && b.getStatus() != BookingStatus.IN_PROGRESS) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot check in");
		}
		b.setCheckInAt(Instant.now());
		if (lat != null && lng != null) {
			double[] coarse = GeoMath.approxPin(lat, lng);
			b.setMeetupLat(coarse[0]);
			b.setMeetupLng(coarse[1]);
		}
		if (b.getStatus() == BookingStatus.ACCEPTED) {
			b.setStatus(BookingStatus.IN_PROGRESS);
		}
		b.setUpdatedAt(Instant.now());
		return bookings.toView(b);
	}

	@Transactional
	public Map<String, Object> checkOut(UUID userId, UUID bookingId) {
		Booking b = bookings.requireParticipant(userId, bookingId);
		requireOffline(b);
		Instant now = Instant.now();
		if (userId.equals(b.getSeekerId())) {
			b.setSeekerCheckoutAt(now);
		}
		if (userId.equals(b.getCompanionId())) {
			b.setCompanionCheckoutAt(now);
		}
		b.setCheckOutAt(now);
		b.setLiveLat(null);
		b.setLiveLng(null);
		b.setLiveUntil(null);
		b.setShareTripConsent(false);
		b.setUpdatedAt(now);
		Map<String, Object> view = bookings.toView(b);
		if (b.getSeekerCheckoutAt() != null && b.getCompanionCheckoutAt() != null) {
			b.setStatus(BookingStatus.COMPLETED);
			b.setUpdatedAt(Instant.now());
			users.findById(b.getSeekerId()).ifPresent(u -> {
				u.setOfflineSessionsCompleted(u.getOfflineSessionsCompleted() + 1);
				users.save(u);
			});
			users.findById(b.getCompanionId()).ifPresent(u -> {
				u.setOfflineSessionsCompleted(u.getOfflineSessionsCompleted() + 1);
				users.save(u);
			});
			view = bookings.toView(b);
			try {
				view.put("escrow", escrow.tryReleaseAfterDualCheckout(bookingId));
			} catch (ResponseStatusException ex) {
				view.put("escrow", Map.of("status", "skipped", "detail", ex.getReason() == null ? "" : ex.getReason()));
			}
		} else {
			view.put("escrow", Map.of("status", "waiting_dual_checkout"));
		}
		return view;
	}

	@Transactional
	public Map<String, Object> shareTrip(UUID userId, UUID bookingId, boolean consent, Double lat, Double lng) {
		Booking b = bookings.requireParticipant(userId, bookingId);
		requireOffline(b);
		if (b.getStatus() != BookingStatus.IN_PROGRESS && b.getStatus() != BookingStatus.ACCEPTED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Share-trip only during active booking");
		}
		b.setShareTripConsent(consent);
		if (consent) {
			if (lat == null || lng == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Coarse lat/lng required with consent");
			}
			double[] coarse = GeoMath.approxPin(lat, lng);
			b.setLiveLat(coarse[0]);
			b.setLiveLng(coarse[1]);
			b.setLiveUntil(Instant.now().plus(2, ChronoUnit.HOURS));
		} else {
			b.setLiveLat(null);
			b.setLiveLng(null);
			b.setLiveUntil(null);
		}
		b.setUpdatedAt(Instant.now());
		return Map.of(
			"status", "ok",
			"shareTripConsent", b.isShareTripConsent(),
			"liveUntil", b.getLiveUntil() == null ? "" : b.getLiveUntil().toString());
	}

	@Transactional(readOnly = true)
	public Map<String, Object> liveLocation(UUID userId, UUID bookingId) {
		Booking b = bookings.requireParticipant(userId, bookingId);
		if (!b.isShareTripConsent() || b.getLiveUntil() == null || Instant.now().isAfter(b.getLiveUntil())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Live location not shared or expired");
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("approxLat", b.getLiveLat());
		out.put("approxLng", b.getLiveLng());
		out.put("until", b.getLiveUntil().toString());
		out.put("note", "Coarse public pin during active booking only");
		return out;
	}

	@Transactional
	public Map<String, Object> triggerSos(UUID userId, UUID bookingId, String message, Double lat, Double lng) {
		Booking b = bookings.requireParticipant(userId, bookingId);
		SosAlert alert = new SosAlert();
		alert.setBookingId(bookingId);
		alert.setReporterId(userId);
		alert.setMessage(message);
		if (lat != null && lng != null) {
			double[] coarse = GeoMath.approxPin(lat, lng);
			alert.setCoarseLat(coarse[0]);
			alert.setCoarseLng(coarse[1]);
		}
		alert.setCreatedAt(Instant.now());
		sos.save(alert);

		UUID other = userId.equals(b.getSeekerId()) ? b.getCompanionId() : b.getSeekerId();
		notifications.notifyUser(other, "SOS", "SOS alert", "A participant triggered SOS on a booking", bookingId);

		for (TrustedContact c : contacts.findByUserIdOrderByCreatedAtDesc(userId)) {
			mailer.sendNotice(c.getEmail(), "The Buddies SOS",
				"Trusted contact alert from " + c.getName() + ": " + (message == null ? "SOS" : message));
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("status", "sos_sent");
		out.put("id", alert.getId().toString());
		out.put("contactsNotified", contacts.findByUserIdOrderByCreatedAtDesc(userId).size());
		return out;
	}

	@Transactional
	public Map<String, String> addContact(UUID userId, String name, String email, String phoneHint) {
		TrustedContact c = new TrustedContact();
		c.setUserId(userId);
		c.setName(name);
		c.setEmail(email);
		c.setPhoneHint(phoneHint);
		contacts.save(c);
		return Map.of("status", "saved", "id", c.getId().toString());
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> listContacts(UUID userId) {
		return contacts.findByUserIdOrderByCreatedAtDesc(userId).stream().map(c -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", c.getId().toString());
			m.put("name", c.getName());
			m.put("email", c.getEmail());
			m.put("phoneHint", c.getPhoneHint() == null ? "" : c.getPhoneHint());
			return m;
		}).toList();
	}

	private static void requireOffline(Booking b) {
		if (!"OFFLINE".equalsIgnoreCase(b.getMode())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Offline booking only");
		}
	}
}

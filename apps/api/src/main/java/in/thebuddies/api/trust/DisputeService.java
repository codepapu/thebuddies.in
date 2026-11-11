package in.thebuddies.api.trust;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.billing.CoinWalletService;
import in.thebuddies.api.booking.Booking;
import in.thebuddies.api.booking.BookingRepository;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.pay.EscrowService;
import in.thebuddies.api.pay.PaymentService;
import lombok.RequiredArgsConstructor;

/**
 * Disputes freeze credits; peer window then admin decision.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class DisputeService {

	private final DisputeCaseRepository disputes;
	private final BookingRepository bookings;
	private final CoinWalletService coins;
	private final NotificationService notifications;
	private final EscrowService escrow;
	private final PaymentService payments;

	@Transactional
	public Map<String, Object> open(UUID openerId, UUID bookingId, String reasonCode, String details, String evidenceKey) {
		Booking b = bookings.findById(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
		if (!openerId.equals(b.getSeekerId()) && !openerId.equals(b.getCompanionId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant");
		}
		if (disputes.existsByBookingIdAndStatusIn(bookingId, List.of("OPEN", "PEER", "ADMIN"))) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Active dispute already exists");
		}
		DisputeCase d = new DisputeCase();
		d.setBookingId(bookingId);
		d.setOpenerId(openerId);
		d.setReasonCode(reasonCode == null ? "OTHER" : reasonCode.toUpperCase(Locale.ROOT));
		d.setDetails(details);
		d.setEvidenceKey(evidenceKey);
		d.setStatus("PEER");
		d.setPeerResolveDeadline(Instant.now().plus(36, ChronoUnit.HOURS));
		d.setCreditsFrozen(true);
		d.setCreatedAt(Instant.now());
		disputes.save(d);
		escrow.freezeForDispute(bookingId);
		UUID other = openerId.equals(b.getSeekerId()) ? b.getCompanionId() : b.getSeekerId();
		notifications.notifyUser(other, "DISPUTE", "Dispute opened",
			"Peer resolve window ~36h. Credits + escrow frozen until resolved.", bookingId);
		return view(d);
	}

	@Transactional
	public Map<String, Object> peerResolve(UUID actorId, UUID disputeId, boolean agree) {
		DisputeCase d = disputes.findById(disputeId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dispute not found"));
		Booking b = bookings.findById(d.getBookingId()).orElseThrow();
		if (!actorId.equals(b.getSeekerId()) && !actorId.equals(b.getCompanionId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant");
		}
		if (!"PEER".equals(d.getStatus())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not in peer window");
		}
		if (agree) {
			d.setStatus("RESOLVED");
			d.setAdminDecision("PEER_AGREE");
			d.setCreditsFrozen(false);
			d.setResolvedAt(Instant.now());
			disputes.save(d);
			coins.releaseHold(b.getSeekerId(), b.getId(), "Dispute peer-resolved — credits unfrozen");
			escrow.unfreezeAfterDispute(b.getId(), true);
		} else {
			d.setStatus("ADMIN");
			disputes.save(d);
		}
		return view(d);
	}

	@Transactional
	public Map<String, Object> adminDecide(UUID adminId, UUID disputeId, String decision, String note) {
		DisputeCase d = disputes.findById(disputeId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dispute not found"));
		String dec = decision == null ? "" : decision.toUpperCase(Locale.ROOT);
		if (!List.of("FULL", "PARTIAL", "NONE", "WARNING", "BAN").contains(dec)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "decision must be FULL|PARTIAL|NONE|WARNING|BAN");
		}
		Booking b = bookings.findById(d.getBookingId()).orElseThrow();
		d.setStatus("RESOLVED");
		d.setAdminDecision(dec);
		d.setAdminNote(note);
		d.setCreditsFrozen(false);
		d.setResolvedAt(Instant.now());
		disputes.save(d);
		if ("FULL".equals(dec) || "PARTIAL".equals(dec)) {
			coins.credit(b.getSeekerId(), 1, "RELEASE", "Dispute " + dec + " credit", b.getId(), false);
		}
		payments.applyDisputeRefund(b.getId(), dec);
		notifications.notifyUser(b.getSeekerId(), "DISPUTE_RESOLVED", "Dispute resolved: " + dec,
			note == null ? "" : note, b.getId());
		notifications.notifyUser(b.getCompanionId(), "DISPUTE_RESOLVED", "Dispute resolved: " + dec,
			note == null ? "" : note, b.getId());
		return view(d);
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> openQueue() {
		return disputes.findTop100ByStatusOrderByCreatedAtDesc("ADMIN").stream().map(this::view).toList();
	}

	@Transactional(readOnly = true)
	public boolean creditsFrozenForBooking(UUID bookingId) {
		return disputes.existsByBookingIdAndStatusIn(bookingId, List.of("OPEN", "PEER", "ADMIN"));
	}

	private Map<String, Object> view(DisputeCase d) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", d.getId().toString());
		m.put("bookingId", d.getBookingId().toString());
		m.put("reasonCode", d.getReasonCode());
		m.put("status", d.getStatus());
		m.put("peerResolveDeadline", d.getPeerResolveDeadline().toString());
		m.put("creditsFrozen", d.isCreditsFrozen());
		m.put("adminDecision", d.getAdminDecision() == null ? "" : d.getAdminDecision());
		m.put("createdAt", d.getCreatedAt().toString());
		return m;
	}
}

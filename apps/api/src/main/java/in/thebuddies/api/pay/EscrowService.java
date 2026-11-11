package in.thebuddies.api.pay;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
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
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Escrow hold / freeze / release (dual checkout or 72h).
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EscrowService {

	private final EscrowHoldRepository escrows;
	private final PayoutLedgerRepository ledger;
	private final UserAccountRepository users;
	private final BookingRepository bookings;
	private final PaymentProperties props;
	private final NotificationService notifications;
	private final InvoiceService invoices;
	private final CoinWalletService coins;
	private final PaymentIntentRepository intents;

	@Transactional
	public EscrowHold open(UUID bookingId, UUID paymentIntentId, int amountPaise) {
		if (escrows.findByBookingId(bookingId).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Escrow already open");
		}
		int commission = amountPaise * props.getCommissionPercent() / 100;
		int companion = amountPaise - commission;
		EscrowHold h = new EscrowHold();
		h.setBookingId(bookingId);
		h.setPaymentIntentId(paymentIntentId);
		h.setAmountPaise(amountPaise);
		h.setCommissionPaise(commission);
		h.setCompanionPaise(companion);
		h.setStatus("HELD");
		h.setReleaseAfter(Instant.now().plus(72, ChronoUnit.HOURS));
		h.setCreatedAt(Instant.now());
		h.setUpdatedAt(Instant.now());
		return escrows.save(h);
	}

	@Transactional
	public void freezeForDispute(UUID bookingId) {
		escrows.findByBookingId(bookingId).ifPresent(h -> {
			if ("HELD".equals(h.getStatus()) || "PENDING_RELEASE".equals(h.getStatus())) {
				h.setFrozenByDispute(true);
				h.setStatus("FROZEN");
				h.setUpdatedAt(Instant.now());
				escrows.save(h);
			}
		});
	}

	@Transactional
	public void unfreezeAfterDispute(UUID bookingId, boolean releaseCompanionShare) {
		escrows.findByBookingId(bookingId).ifPresent(h -> {
			h.setFrozenByDispute(false);
			h.setUpdatedAt(Instant.now());
			if (releaseCompanionShare) {
				release(h, "DISPUTE_PARTIAL");
			} else {
				h.setStatus("HELD");
				escrows.save(h);
			}
		});
	}

	@Transactional
	public void applyDisputeOutcome(UUID bookingId, String decision) {
		escrows.findByBookingId(bookingId).ifPresent(h -> {
			h.setFrozenByDispute(false);
			h.setUpdatedAt(Instant.now());
			if ("FULL".equals(decision)) {
				h.setStatus("REFUNDED");
				escrows.save(h);
				stubRazorpayRefund(h, h.getAmountPaise(), "FULL dispute refund");
				bookings.findById(bookingId).ifPresent(b ->
					notifications.notifyUser(b.getSeekerId(), "REFUND", "Full refund queued",
						"Dispute FULL — Razorpay refund stub until company entity live.", bookingId));
			} else if ("PARTIAL".equals(decision)) {
				int half = h.getAmountPaise() / 2;
				h.setCompanionPaise(Math.max(0, h.getCompanionPaise() - half));
				stubRazorpayRefund(h, half, "PARTIAL dispute refund");
				release(h, "DISPUTE_PARTIAL");
			} else if ("NONE".equals(decision)) {
				release(h, "DISPUTE_NONE");
			} else {
				h.setStatus("HELD");
				escrows.save(h);
			}
		});
	}

	private void stubRazorpayRefund(EscrowHold h, int amountPaise, String note) {
		String paymentId = intents.findById(h.getPaymentIntentId())
			.map(PaymentIntent::getRazorpayPaymentId)
			.orElse("");
		if (props.liveCheckoutAllowed() && paymentId != null && !paymentId.isBlank()) {
			log.warn("Live Razorpay refund not auto-fired yet — queue for ops: paymentId={} amount={} note={}",
				paymentId, amountPaise, note);
		} else {
			log.info("Stub Razorpay refund booking={} amountPaise={} note={}",
				h.getBookingId(), amountPaise, note);
		}
	}

	@Transactional(readOnly = true)
	public Map<String, Object> viewForBooking(UUID bookingId) {
		EscrowHold h = escrows.findByBookingId(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No escrow"));
		return view(h);
	}

	@Transactional
	public Map<String, Object> tryReleaseAfterDualCheckout(UUID bookingId) {
		Booking b = bookings.findById(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
		if (b.getSeekerCheckoutAt() == null || b.getCompanionCheckoutAt() == null) {
			return Map.of("status", "waiting_dual_checkout");
		}
		EscrowHold h = escrows.findByBookingId(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No escrow"));
		if (h.isFrozenByDispute()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Escrow frozen by dispute");
		}
		release(h, "DUAL_CHECKOUT");
		return view(h);
	}

	@Transactional
	public int autoReleaseDue() {
		int n = 0;
		for (EscrowHold h : escrows.findByStatusAndReleaseAfterBeforeAndFrozenByDisputeFalse(
			"HELD", Instant.now())) {
			release(h, "AUTO_72H");
			n++;
		}
		return n;
	}

	private void release(EscrowHold h, String reason) {
		if ("RELEASED".equals(h.getStatus())) {
			return;
		}
		Booking b = bookings.findById(h.getBookingId()).orElse(null);
		if (b == null) {
			return;
		}
		UserAccount companion = users.findById(b.getCompanionId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Companion missing"));
		if (!companion.isPayoutAccountVerified()) {
			h.setStatus("PENDING_KYC");
			h.setUpdatedAt(Instant.now());
			escrows.save(h);
			notifications.notifyUser(companion.getId(), "PAYOUT_KYC", "Complete payout KYC",
				"Session earnings are held until PAN + UPI/bank verify.", b.getId());
			return;
		}
		companion.setPayoutBalancePaise(companion.getPayoutBalancePaise() + h.getCompanionPaise());
		users.save(companion);
		PayoutLedgerEntry e = new PayoutLedgerEntry();
		e.setUserId(companion.getId());
		e.setEscrowId(h.getId());
		e.setAmountPaise(h.getCompanionPaise());
		e.setEntryType("ESCROW_RELEASE");
		e.setNote(reason + " — marketplace fee " + props.getCommissionPercent() + "%");
		e.setCreatedAt(Instant.now());
		ledger.save(e);
		h.setStatus("RELEASED");
		h.setReleasedAt(Instant.now());
		h.setUpdatedAt(Instant.now());
		escrows.save(h);
		invoices.createForEscrow(b.getSeekerId(), b.getId(), h);
		coins.maybeReferralReward(b.getSeekerId());
		notifications.notifyUser(companion.getId(), "ESCROW_RELEASED", "Earnings released",
			"₹" + (h.getCompanionPaise() / 100.0) + " added to payout balance (after fee).", b.getId());
	}

	public Map<String, Object> view(EscrowHold h) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", h.getId().toString());
		m.put("bookingId", h.getBookingId().toString());
		m.put("amountPaise", h.getAmountPaise());
		m.put("commissionPaise", h.getCommissionPaise());
		m.put("companionPaise", h.getCompanionPaise());
		m.put("status", h.getStatus());
		m.put("frozenByDispute", h.isFrozenByDispute());
		m.put("releaseAfter", h.getReleaseAfter() == null ? "" : h.getReleaseAfter().toString());
		m.put("releasedAt", h.getReleasedAt() == null ? "" : h.getReleasedAt().toString());
		return m;
	}
}

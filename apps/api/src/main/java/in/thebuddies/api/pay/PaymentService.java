package in.thebuddies.api.pay;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import in.thebuddies.api.booking.Booking;
import in.thebuddies.api.booking.BookingRepository;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * Create/verify INR payment intents + webhook handling.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

	private final PaymentIntentRepository intents;
	private final BookingRepository bookings;
	private final UserAccountRepository users;
	private final RazorpayGateway gateway;
	private final RazorpaySignature signatures;
	private final PaymentProperties props;
	private final EscrowService escrow;
	private final InvoiceService invoices;
	private final ChargebackCaseRepository chargebacks;
	private final NotificationService notifications;
	private final ObjectMapper objectMapper;
	private final KycGateService kycGate;
	private final PayoutLedgerRepository ledger;

	@Transactional(readOnly = true)
	public Map<String, Object> status() {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("currency", "INR");
		m.put("razorpayEnabled", props.isRazorpayEnabled());
		m.put("liveCheckoutAllowed", props.liveCheckoutAllowed());
		m.put("companyEntityReady", props.isCompanyEntityReady());
		m.put("commissionPercent", props.getCommissionPercent());
		m.put("minPayoutPaise", props.getMinPayoutPaise());
		m.put("smsEnabled", props.isSmsEnabled());
		m.put("digilockerEnabled", props.isDigilockerEnabled());
		m.put("methods", props.liveCheckoutAllowed()
			? java.util.List.of("UPI", "CARD", "NETBANKING", "WALLET")
			: java.util.List.of("STUB"));
		m.put("lawyerCaGate", "Company entity + lawyer + CA sign-off required before public paid launch");
		m.put("keyIdPublic", props.isRazorpayEnabled() ? props.getRazorpayKeyId() : "");
		return m;
	}

	@Transactional
	public Map<String, Object> createBookingPayment(UUID userId, UUID bookingId, String idempotencyKey, Integer amountPaise) {
		if (!"INR".equals("INR")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INR only");
		}
		Booking b = bookings.findById(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
		if (!userId.equals(b.getSeekerId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only seeker pays for booking escrow");
		}
		if ("OFFLINE".equalsIgnoreCase(b.getMode())) {
			kycGate.assertPaidOfflineAllowed(userId);
		}
		String key = idempotencyKey == null || idempotencyKey.isBlank()
			? "pay-" + bookingId + "-" + userId
			: idempotencyKey.trim();
		var existing = intents.findByIdempotencyKey(key);
		if (existing.isPresent()) {
			return view(existing.get());
		}
		int amount = amountPaise != null ? amountPaise
			: (b.getAmountPaise() != null ? b.getAmountPaise() : 0);
		if (amount < 100) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amountPaise must be ≥ 100 (₹1)");
		}
		assertInrCaps(userId, amount);
		if (props.isRazorpayEnabled() && !props.isCompanyEntityReady()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Company entity required before live Razorpay checkout");
		}
		Map<String, Object> order = gateway.createOrder(amount, "INR", "bk_" + bookingId.toString().substring(0, 8), "booking escrow");
		PaymentIntent intent = new PaymentIntent();
		intent.setBookingId(bookingId);
		intent.setUserId(userId);
		intent.setPurpose("BOOKING_ESCROW");
		intent.setAmountPaise(amount);
		intent.setCurrency("INR");
		intent.setStatus("PENDING");
		intent.setIdempotencyKey(key);
		intent.setRazorpayOrderId(String.valueOf(order.get("id")));
		intent.setPendingUntil(Instant.now().plus(15, ChronoUnit.MINUTES));
		intent.setCreatedAt(Instant.now());
		intent.setUpdatedAt(Instant.now());
		intent = intents.save(intent);
		b.setAmountPaise(amount);
		b.setCurrency("INR");
		b.setPaymentRequired(true);
		b.setUpdatedAt(Instant.now());
		bookings.save(b);
		Map<String, Object> out = view(intent);
		out.put("order", order);
		out.put("keyId", props.isRazorpayEnabled() ? props.getRazorpayKeyId() : "stub_key");
		return out;
	}

	@Transactional
	public Map<String, Object> confirmStubOrVerify(
		UUID userId,
		UUID intentId,
		String paymentId,
		String signature) {
		PaymentIntent intent = intents.findById(intentId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Intent not found"));
		if (!intent.getUserId().equals(userId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your payment");
		}
		if ("CAPTURED".equals(intent.getStatus())) {
			return view(intent);
		}
		if (gateway.isLive()) {
			if (paymentId == null || signature == null
				|| !signatures.verifyPayment(props.getRazorpayKeySecret(), intent.getRazorpayOrderId(), paymentId, signature)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Razorpay signature");
			}
			intent.setRazorpayPaymentId(paymentId);
		} else {
			intent.setRazorpayPaymentId(paymentId == null ? "pay_stub_" + UUID.randomUUID().toString().substring(0, 8) : paymentId);
		}
		capture(intent);
		return view(intent);
	}

	@Transactional
	public Map<String, String> handleWebhook(byte[] rawBody, String signatureHeader) {
		String body = new String(rawBody, StandardCharsets.UTF_8);
		if (props.isRazorpayEnabled()) {
			if (!signatures.matches(props.getRazorpayWebhookSecret(), body, signatureHeader)) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bad webhook signature");
			}
		}
		try {
			JsonNode root = objectMapper.readTree(body);
			String event = root.path("event").asText("");
			JsonNode entity = root.path("payload").path("payment").path("entity");
			if (entity.isMissingNode()) {
				entity = root.path("payload").path("order").path("entity");
			}
			String orderId = entity.path("order_id").asText(entity.path("id").asText(""));
			String paymentId = entity.path("id").asText("");
			if ("payment.captured".equals(event) || "order.paid".equals(event)) {
				intents.findByRazorpayOrderId(orderId).ifPresent(intent -> {
					if (!"CAPTURED".equals(intent.getStatus())) {
						intent.setRazorpayPaymentId(paymentId);
						capture(intent);
					}
				});
			} else if ("payment.failed".equals(event)) {
				intents.findByRazorpayOrderId(orderId).ifPresent(intent -> {
					intent.setStatus("FAILED");
					intent.setFailureReason("webhook payment.failed");
					intent.setUpdatedAt(Instant.now());
					intents.save(intent);
				});
			} else if (event.contains("dispute") || event.contains("chargeback")) {
				intents.findByRazorpayOrderId(orderId).ifPresent(intent -> openChargeback(intent, event));
			}
		} catch (ResponseStatusException e) {
			throw e;
		} catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid webhook JSON");
		}
		return Map.of("status", "ok");
	}

	@Transactional
	public int dropExpiredPending() {
		int n = 0;
		for (PaymentIntent i : intents.findByStatusAndPendingUntilBefore("PENDING", Instant.now())) {
			i.setStatus("EXPIRED");
			i.setFailureReason("15 min pending timeout");
			i.setUpdatedAt(Instant.now());
			intents.save(i);
			n++;
		}
		return n;
	}

	@Transactional
	public Map<String, Object> tipInr(UUID fromUserId, UUID toUserId, int amountPaise, UUID bookingId) {
		if (fromUserId.equals(toUserId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot tip yourself");
		}
		if (amountPaise < 100) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Min tip ₹1");
		}
		assertInrCaps(fromUserId, amountPaise);
		int tipFee = Math.max(0, amountPaise * 2 / 100); // optional small fee ≤2%
		int companion = amountPaise - tipFee;
		recordInrSpend(fromUserId, amountPaise);
		UserAccount to = users.findById(toUserId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found"));
		to.setPayoutBalancePaise(to.getPayoutBalancePaise() + companion);
		users.save(to);
		PayoutLedgerEntry e = new PayoutLedgerEntry();
		e.setUserId(toUserId);
		e.setAmountPaise(companion);
		e.setEntryType("TIP");
		e.setNote("Tip after session — near-100% to companion; fee " + tipFee + " paise");
		e.setCreatedAt(Instant.now());
		ledger.save(e);
		notifications.notifyUser(toUserId, "TIP", "Tip received",
			"₹" + (companion / 100.0) + " added to payout balance.", bookingId);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("status", "ok");
		m.put("grossPaise", amountPaise);
		m.put("feePaise", tipFee);
		m.put("companionPaise", companion);
		m.put("note", "Tips go almost entirely to the companion. Marketplace, not employer.");
		return m;
	}

	@Transactional
	public Map<String, Object> setInrCaps(UUID userId, Integer daily, Integer weekly) {
		UserAccount u = users.findById(userId).orElseThrow();
		u.setDailyInrCap(daily);
		u.setWeeklyInrCap(weekly);
		users.save(u);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("dailyInrCapPaise", u.getDailyInrCap());
		m.put("weeklyInrCapPaise", u.getWeeklyInrCap());
		m.put("optIn", true);
		return m;
	}

	@Transactional
	public void applyDisputeRefund(UUID bookingId, String decision) {
		escrow.applyDisputeOutcome(bookingId, decision);
	}

	private void capture(PaymentIntent intent) {
		intent.setStatus("CAPTURED");
		intent.setUpdatedAt(Instant.now());
		intents.save(intent);
		recordInrSpend(intent.getUserId(), intent.getAmountPaise());
		if (intent.getBookingId() != null) {
			escrow.open(intent.getBookingId(), intent.getId(), intent.getAmountPaise());
		}
		invoices.createForPayment(intent.getUserId(), intent.getBookingId(), intent.getId(), intent.getAmountPaise());
		notifications.notifyUser(intent.getUserId(), "PAYMENT_CAPTURED", "Payment received",
			"₹" + (intent.getAmountPaise() / 100.0) + " held in escrow until both check out (or 72h).",
			intent.getBookingId());
	}

	private void openChargeback(PaymentIntent intent, String detail) {
		ChargebackCase c = new ChargebackCase();
		c.setPaymentIntentId(intent.getId());
		c.setStatus("OPEN");
		c.setDetail(detail);
		c.setCreatedAt(Instant.now());
		chargebacks.save(c);
		if (intent.getBookingId() != null) {
			escrow.freezeForDispute(intent.getBookingId());
		}
		users.findById(intent.getUserId()).ifPresent(u -> {
			u.setSuspended(true);
			u.setSuspendReason("Chargeback review");
			users.save(u);
		});
	}

	private void assertInrCaps(UUID userId, int amountPaise) {
		UserAccount u = users.findById(userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		String day = LocalDate.now(ZoneOffset.UTC).toString();
		String week = LocalDate.now(ZoneOffset.UTC).get(WeekFields.ISO.weekBasedYear())
			+ "-W" + LocalDate.now(ZoneOffset.UTC).get(WeekFields.ISO.weekOfWeekBasedYear());
		if (!day.equals(u.getInrSpendDayKey())) {
			u.setInrSpendDayKey(day);
			u.setInrSpendToday(0);
		}
		if (!week.equals(u.getInrSpendWeekKey())) {
			u.setInrSpendWeekKey(week);
			u.setInrSpendWeek(0);
		}
		if (u.getDailyInrCap() != null && u.getInrSpendToday() + amountPaise > u.getDailyInrCap()) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Daily INR spend cap");
		}
		if (u.getWeeklyInrCap() != null && u.getInrSpendWeek() + amountPaise > u.getWeeklyInrCap()) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Weekly INR spend cap");
		}
		users.save(u);
	}

	private void recordInrSpend(UUID userId, int amountPaise) {
		users.findById(userId).ifPresent(u -> {
			u.setInrSpendToday(u.getInrSpendToday() + amountPaise);
			u.setInrSpendWeek(u.getInrSpendWeek() + amountPaise);
			users.save(u);
		});
	}

	public static String sha256(String raw) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private Map<String, Object> view(PaymentIntent i) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", i.getId().toString());
		m.put("bookingId", i.getBookingId() == null ? "" : i.getBookingId().toString());
		m.put("purpose", i.getPurpose());
		m.put("amountPaise", i.getAmountPaise());
		m.put("currency", i.getCurrency());
		m.put("status", i.getStatus());
		m.put("razorpayOrderId", i.getRazorpayOrderId() == null ? "" : i.getRazorpayOrderId());
		m.put("pendingUntil", i.getPendingUntil() == null ? "" : i.getPendingUntil().toString());
		m.put("provider", gateway.isLive() ? "RAZORPAY" : "STUB");
		return m;
	}
}

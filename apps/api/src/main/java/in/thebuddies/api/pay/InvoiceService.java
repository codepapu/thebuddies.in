package in.thebuddies.api.pay;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/**
 * Invoice text + GST/TDS notes for CA (not a substitute for lawyer/CA sign-off).
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class InvoiceService {

	private static final AtomicInteger SEQ = new AtomicInteger(1000);
	private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

	private final InvoiceRecordRepository invoices;

	@Transactional
	public InvoiceRecord createForPayment(UUID userId, UUID bookingId, UUID intentId, int amountPaise) {
		InvoiceRecord inv = new InvoiceRecord();
		inv.setUserId(userId);
		inv.setBookingId(bookingId);
		inv.setPaymentIntentId(intentId);
		inv.setInvoiceNumber("TB-" + DAY.format(Instant.now()) + "-" + SEQ.incrementAndGet());
		inv.setAmountPaise(amountPaise);
		inv.setGstNote("GST: confirm with CA once company entity is live. Marketplace invoices may need GSTIN.");
		inv.setTdsNote("TDS: companion payouts may attract TDS u/s 194O — confirm with CA before public launch.");
		inv.setBodyText(buildBody(inv.getInvoiceNumber(), amountPaise, bookingId));
		inv.setCreatedAt(Instant.now());
		return invoices.save(inv);
	}

	@Transactional
	public InvoiceRecord createForEscrow(UUID seekerId, UUID bookingId, EscrowHold hold) {
		return createForPayment(seekerId, bookingId, hold.getPaymentIntentId(), hold.getAmountPaise());
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> list(UUID userId) {
		return invoices.findTop100ByUserIdOrderByCreatedAtDesc(userId).stream().map(this::view).toList();
	}

	@Transactional(readOnly = true)
	public Map<String, Object> get(UUID userId, UUID id) {
		return view(invoices.findByIdAndUserId(id, userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found")));
	}

	@Transactional(readOnly = true)
	public String plainText(UUID userId, UUID id) {
		return invoices.findByIdAndUserId(id, userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"))
			.getBodyText();
	}

	private String buildBody(String number, int amountPaise, UUID bookingId) {
		return """
			The Buddies — Invoice %s
			Currency: INR
			Amount: ₹%.2f (%d paise)
			Booking: %s
			Marketplace, not employer. Platonic hangouts only. 18+.

			%s
			%s

			Lawyer + CA sign-off required before public paid launch.
			""".formatted(
			number,
			amountPaise / 100.0,
			amountPaise,
			bookingId == null ? "—" : bookingId,
			"GST: confirm with CA once company entity is live.",
			"TDS: companion payouts may attract TDS — confirm with CA.");
	}

	private Map<String, Object> view(InvoiceRecord i) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", i.getId().toString());
		m.put("invoiceNumber", i.getInvoiceNumber());
		m.put("amountPaise", i.getAmountPaise());
		m.put("gstNote", i.getGstNote());
		m.put("tdsNote", i.getTdsNote());
		m.put("bodyText", i.getBodyText());
		m.put("createdAt", i.getCreatedAt().toString());
		return m;
	}
}

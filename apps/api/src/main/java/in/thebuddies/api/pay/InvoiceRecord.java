package in.thebuddies.api.pay;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Invoice text for CA / user download (GST/TDS notes).
 *
 * @author code.papu
 */
@Entity
@Table(name = "invoices")
@Getter
@Setter
public class InvoiceRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "booking_id")
	private UUID bookingId;

	@Column(name = "payment_intent_id")
	private UUID paymentIntentId;

	@Column(name = "invoice_number", nullable = false, unique = true, length = 32)
	private String invoiceNumber;

	@Column(name = "amount_paise", nullable = false)
	private int amountPaise;

	@Column(name = "gst_note", length = 500)
	private String gstNote;

	@Column(name = "tds_note", length = 500)
	private String tdsNote;

	@Column(name = "body_text", nullable = false, length = 8000)
	private String bodyText;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

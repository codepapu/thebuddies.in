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
 * Idempotent INR payment intent (Razorpay order or stub).
 *
 * @author code.papu
 */
@Entity
@Table(name = "payment_intents")
@Getter
@Setter
public class PaymentIntent {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id")
	private UUID bookingId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(nullable = false, length = 32)
	private String purpose;

	@Column(name = "amount_paise", nullable = false)
	private int amountPaise;

	@Column(nullable = false, length = 3)
	private String currency = "INR";

	@Column(nullable = false, length = 32)
	private String status;

	@Column(name = "idempotency_key", nullable = false, unique = true, length = 64)
	private String idempotencyKey;

	@Column(name = "razorpay_order_id", length = 64)
	private String razorpayOrderId;

	@Column(name = "razorpay_payment_id", length = 64)
	private String razorpayPaymentId;

	@Column(name = "failure_reason", length = 500)
	private String failureReason;

	@Column(name = "pending_until")
	private Instant pendingUntil;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();
}

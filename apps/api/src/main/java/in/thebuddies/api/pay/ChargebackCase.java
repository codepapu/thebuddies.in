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
 * Chargeback freeze + admin review.
 *
 * @author code.papu
 */
@Entity
@Table(name = "chargeback_cases")
@Getter
@Setter
public class ChargebackCase {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "payment_intent_id", nullable = false)
	private UUID paymentIntentId;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(length = 1000)
	private String detail;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "resolved_at")
	private Instant resolvedAt;
}

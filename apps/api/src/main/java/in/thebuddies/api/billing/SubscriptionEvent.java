package in.thebuddies.api.billing;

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
 * Audit trail for subscription changes.
 *
 * @author code.papu
 */
@Entity
@Table(name = "subscription_events")
@Getter
@Setter
public class SubscriptionEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "from_tier", length = 32)
	private String fromTier;

	@Column(name = "to_tier", nullable = false, length = 32)
	private String toTier;

	@Column(name = "event_type", nullable = false, length = 32)
	private String eventType;

	@Column(length = 500)
	private String note;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

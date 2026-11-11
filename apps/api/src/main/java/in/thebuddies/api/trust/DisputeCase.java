package in.thebuddies.api.trust;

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
 * Booking dispute with peer-resolve window then admin decision.
 *
 * @author code.papu
 */
@Entity
@Table(name = "disputes")
@Getter
@Setter
public class DisputeCase {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id", nullable = false)
	private UUID bookingId;

	@Column(name = "opener_id", nullable = false)
	private UUID openerId;

	@Column(name = "reason_code", nullable = false, length = 64)
	private String reasonCode;

	@Column(length = 2000)
	private String details;

	@Column(name = "evidence_key", length = 512)
	private String evidenceKey;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(name = "peer_resolve_deadline", nullable = false)
	private Instant peerResolveDeadline;

	@Column(name = "admin_decision", length = 32)
	private String adminDecision;

	@Column(name = "admin_note", length = 1000)
	private String adminNote;

	@Column(name = "credits_frozen", nullable = false)
	private boolean creditsFrozen = true;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "resolved_at")
	private Instant resolvedAt;
}

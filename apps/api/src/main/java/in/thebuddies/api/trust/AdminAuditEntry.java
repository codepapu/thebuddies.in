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
 * Admin action audit trail.
 *
 * @author code.papu
 */
@Entity
@Table(name = "admin_audit_log")
@Getter
@Setter
public class AdminAuditEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "admin_id", nullable = false)
	private UUID adminId;

	@Column(nullable = false, length = 64)
	private String action;

	@Column(name = "target_type", nullable = false, length = 64)
	private String targetType;

	@Column(name = "target_id", length = 64)
	private String targetId;

	@Column(length = 1000)
	private String detail;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

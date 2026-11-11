package in.thebuddies.api.call;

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
 * Who joined / left a booking call — never stores media.
 *
 * @author code.papu
 */
@Entity
@Table(name = "call_audit_events")
@Getter
@Setter
public class CallAuditEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id", nullable = false)
	private UUID bookingId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "event_type", nullable = false, length = 32)
	private String eventType;

	@Column(name = "call_mode", nullable = false, length = 16)
	private String callMode;

	@Column(length = 500)
	private String detail;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

}

package in.thebuddies.api.social;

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
 * Report queue item (message / user / booking).
 *
 * @author code.papu
 */
@Entity
@Table(name = "moderation_reports")
@Getter
@Setter
public class ModerationReport {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "reporter_id", nullable = false)
	private UUID reporterId;

	@Column(name = "target_user_id")
	private UUID targetUserId;

	@Column(name = "booking_id")
	private UUID bookingId;

	@Column(name = "message_id")
	private UUID messageId;

	@Column(nullable = false, length = 64)
	private String reason;

	@Column(length = 1000)
	private String details;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

}

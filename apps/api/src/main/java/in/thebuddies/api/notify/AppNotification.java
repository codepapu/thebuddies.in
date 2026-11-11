package in.thebuddies.api.notify;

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
 * In-app notification (no SMS).
 *
 * @author code.papu
 */
@Entity
@Table(name = "app_notifications")
@Getter
@Setter
public class AppNotification {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(nullable = false, length = 64)
	private String type;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, length = 1000)
	private String body;

	@Column(name = "booking_id")
	private UUID bookingId;

	@Column(name = "read_flag", nullable = false)
	private boolean readFlag;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

}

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
 * In-app + email support ticket.
 *
 * @author code.papu
 */
@Entity
@Table(name = "support_tickets")
@Getter
@Setter
public class SupportTicket {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id")
	private UUID userId;

	@Column(nullable = false, length = 320)
	private String email;

	@Column(nullable = false, length = 64)
	private String category;

	@Column(nullable = false, length = 200)
	private String subject;

	@Column(nullable = false, length = 4000)
	private String body;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

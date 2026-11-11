package in.thebuddies.api.chat;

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
 * Human text chat message tied to a booking.
 *
 * @author code.papu
 */
@Entity
@Table(name = "chat_messages")
@Getter
@Setter
public class ChatMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id", nullable = false)
	private UUID bookingId;

	@Column(name = "sender_id", nullable = false)
	private UUID senderId;

	@Column(nullable = false, length = 2000)
	private String body;

	@Column(name = "leak_warned", nullable = false)
	private boolean leakWarned;

	@Column(name = "read_at")
	private Instant readAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

}

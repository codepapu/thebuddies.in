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
 * Mutual block for booking/chat.
 *
 * @author code.papu
 */
@Entity
@Table(name = "user_blocks")
@Getter
@Setter
public class UserBlock {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "blocker_id", nullable = false)
	private UUID blockerId;

	@Column(name = "blocked_id", nullable = false)
	private UUID blockedId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

}

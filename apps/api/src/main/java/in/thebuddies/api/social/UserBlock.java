package in.thebuddies.api.social;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Mutual block for booking/chat.
 *
 * @author code.papu
 */
@Entity
@Table(name = "user_blocks")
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

	public UUID getId() {
		return id;
	}

	public UUID getBlockerId() {
		return blockerId;
	}

	public void setBlockerId(UUID blockerId) {
		this.blockerId = blockerId;
	}

	public UUID getBlockedId() {
		return blockedId;
	}

	public void setBlockedId(UUID blockedId) {
		this.blockedId = blockedId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}

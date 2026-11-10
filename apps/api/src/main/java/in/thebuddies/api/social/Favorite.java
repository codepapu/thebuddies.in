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
 * Seeker shortlist of companions.
 *
 * @author code.papu
 */
@Entity
@Table(name = "favorites")
public class Favorite {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "seeker_id", nullable = false)
	private UUID seekerId;

	@Column(name = "companion_id", nullable = false)
	private UUID companionId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	public UUID getId() {
		return id;
	}

	public UUID getSeekerId() {
		return seekerId;
	}

	public void setSeekerId(UUID seekerId) {
		this.seekerId = seekerId;
	}

	public UUID getCompanionId() {
		return companionId;
	}

	public void setCompanionId(UUID companionId) {
		this.companionId = companionId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}

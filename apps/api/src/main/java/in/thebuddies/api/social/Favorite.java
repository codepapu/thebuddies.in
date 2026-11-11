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
 * Seeker shortlist of companions.
 *
 * @author code.papu
 */
@Entity
@Table(name = "favorites")
@Getter
@Setter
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

}

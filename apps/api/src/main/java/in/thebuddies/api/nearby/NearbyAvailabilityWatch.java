package in.thebuddies.api.nearby;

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
 * Seeker watch: notify when a companion becomes available near this pin.
 *
 * @author code.papu
 */
@Entity
@Table(name = "nearby_availability_watches")
@Getter
@Setter
public class NearbyAvailabilityWatch {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "seeker_id", nullable = false)
	private UUID seekerId;

	@Column(nullable = false)
	private double lat;

	@Column(nullable = false)
	private double lng;

	@Column(length = 64)
	private String activity;

	@Column(nullable = false)
	private boolean enabled = true;

	@Column(name = "last_notified_at")
	private Instant lastNotifiedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

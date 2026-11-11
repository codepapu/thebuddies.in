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
 * City launch waitlist email capture.
 *
 * @author code.papu
 */
@Entity
@Table(name = "city_waitlist")
@Getter
@Setter
public class CityWaitlistEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, length = 320)
	private String email;

	@Column(nullable = false, length = 120)
	private String city;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

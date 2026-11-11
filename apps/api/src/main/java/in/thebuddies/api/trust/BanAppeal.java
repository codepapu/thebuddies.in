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
 * One ban appeal per account.
 *
 * @author code.papu
 */
@Entity
@Table(name = "ban_appeals")
@Getter
@Setter
public class BanAppeal {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(nullable = false, length = 2000)
	private String reason;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

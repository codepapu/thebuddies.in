package in.thebuddies.api.offline;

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
 * SOS trusted contact (email notify — no SMS).
 *
 * @author code.papu
 */
@Entity
@Table(name = "trusted_contacts")
@Getter
@Setter
public class TrustedContact {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, length = 320)
	private String email;

	@Column(name = "phone_hint", length = 32)
	private String phoneHint;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

}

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
 * Admin-issued promo / influencer codes → coins.
 *
 * @author code.papu
 */
@Entity
@Table(name = "promo_codes")
@Getter
@Setter
public class PromoCode {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, unique = true, length = 64)
	private String code;

	@Column(name = "coin_amount", nullable = false)
	private int coinAmount;

	@Column(name = "max_redemptions", nullable = false)
	private int maxRedemptions = 100;

	@Column(nullable = false)
	private int redemptions;

	@Column(nullable = false)
	private boolean active = true;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

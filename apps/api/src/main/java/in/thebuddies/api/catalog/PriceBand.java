package in.thebuddies.api.catalog;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * S1–S5 INR bands per city (draft).
 *
 * @author code.papu
 */
@Entity
@Table(name = "price_bands")
@Getter
@Setter
public class PriceBand {

	@Id
	private UUID id;

	@Column(name = "city_id", nullable = false)
	private UUID cityId;

	@Column(nullable = false, length = 8)
	private String band;

	@Column(name = "min_inr", nullable = false)
	private int minInr;

	@Column(name = "max_inr", nullable = false)
	private int maxInr;

}

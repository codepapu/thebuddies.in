package in.thebuddies.api.catalog;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Locality with optional premium boost.
 *
 * @author code.papu
 */
@Entity
@Table(name = "localities")
@Getter
@Setter
public class Locality {

	@Id
	private UUID id;

	@Column(name = "city_id", nullable = false)
	private UUID cityId;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(name = "premium_boost_percent", nullable = false)
	private int premiumBoostPercent;

	@Column(name = "approx_lat")
	private Double approxLat;

	@Column(name = "approx_lng")
	private Double approxLng;

}

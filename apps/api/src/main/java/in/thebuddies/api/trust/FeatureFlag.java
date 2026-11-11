package in.thebuddies.api.trust;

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
 * Kill switches / maintenance flags (global or per city).
 *
 * @author code.papu
 */
@Entity
@Table(name = "feature_flags")
@Getter
@Setter
public class FeatureFlag {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "flag_key", nullable = false, unique = true, length = 64)
	private String flagKey;

	@Column(name = "city_code", length = 64)
	private String cityCode;

	@Column(nullable = false)
	private boolean enabled = true;

	@Column(length = 250)
	private String note;
}

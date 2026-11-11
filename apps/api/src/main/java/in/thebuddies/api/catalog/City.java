package in.thebuddies.api.catalog;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * City 1+ pricing geography (P04).
 *
 * @author code.papu
 */
@Entity
@Table(name = "cities")
@Getter
@Setter
public class City {

	@Id
	private UUID id;

	@Column(nullable = false, unique = true, length = 64)
	private String code;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, length = 64)
	private String timezone = "Asia/Kolkata";

	@Column(nullable = false)
	private boolean active = true;

}

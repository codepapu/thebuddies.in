package in.thebuddies.api.availability;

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
 * Weekly availability slot (IST minutes from midnight).
 *
 * @author code.papu
 */
@Entity
@Table(name = "companion_availability")
@Getter
@Setter
public class CompanionAvailability {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "day_of_week", nullable = false)
	private int dayOfWeek;

	@Column(name = "start_minute", nullable = false)
	private int startMinute;

	@Column(name = "end_minute", nullable = false)
	private int endMinute;

}

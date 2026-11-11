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
 * In-app SOS alert (P04).
 *
 * @author code.papu
 */
@Entity
@Table(name = "sos_alerts")
@Getter
@Setter
public class SosAlert {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id", nullable = false)
	private UUID bookingId;

	@Column(name = "reporter_id", nullable = false)
	private UUID reporterId;

	@Column(length = 1000)
	private String message;

	@Column(name = "coarse_lat")
	private Double coarseLat;

	@Column(name = "coarse_lng")
	private Double coarseLng;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

}

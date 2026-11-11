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
 * Two-way rating after COMPLETED booking.
 *
 * @author code.papu
 */
@Entity
@Table(name = "booking_ratings")
@Getter
@Setter
public class BookingRating {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id", nullable = false)
	private UUID bookingId;

	@Column(name = "rater_id", nullable = false)
	private UUID raterId;

	@Column(name = "ratee_id", nullable = false)
	private UUID rateeId;

	@Column(nullable = false)
	private int stars;

	@Column(name = "review_text", length = 1000)
	private String reviewText;

	@Column(nullable = false)
	private boolean moderated;

	@Column(nullable = false)
	private boolean hidden;

	@Column(name = "felt_safe")
	private Boolean feltSafe;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface BookingRatingRepository extends JpaRepository<BookingRating, UUID> {

	boolean existsByBookingIdAndRaterId(UUID bookingId, UUID raterId);
	List<BookingRating> findTop100ByRateeIdAndHiddenFalseOrderByCreatedAtDesc(UUID rateeId);

	List<BookingRating> findByRateeIdAndHiddenFalseOrderByCreatedAtDesc(UUID rateeId);
}

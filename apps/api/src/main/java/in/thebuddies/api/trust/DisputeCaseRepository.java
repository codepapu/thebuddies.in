package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface DisputeCaseRepository extends JpaRepository<DisputeCase, UUID> {

	List<DisputeCase> findTop100ByStatusOrderByCreatedAtDesc(String status);

	List<DisputeCase> findByStatusOrderByCreatedAtDesc(String status);
	List<DisputeCase> findByBookingId(UUID bookingId);
	boolean existsByBookingIdAndStatusIn(UUID bookingId, List<String> statuses);
}

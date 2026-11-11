package in.thebuddies.api.pay;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface EscrowHoldRepository extends JpaRepository<EscrowHold, UUID> {

	Optional<EscrowHold> findByBookingId(UUID bookingId);

	List<EscrowHold> findByStatusAndReleaseAfterBeforeAndFrozenByDisputeFalse(String status, Instant cutoff);

	List<EscrowHold> findTop100ByStatusOrderByCreatedAtDesc(String status);
}

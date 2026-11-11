package in.thebuddies.api.availability;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface CompanionBlackoutRepository extends JpaRepository<CompanionBlackout, UUID> {

	List<CompanionBlackout> findByUserIdOrderByStartAtAsc(UUID userId);
}

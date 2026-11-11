package in.thebuddies.api.nearby;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface NearbyAvailabilityWatchRepository extends JpaRepository<NearbyAvailabilityWatch, UUID> {

	List<NearbyAvailabilityWatch> findBySeekerIdOrderByCreatedAtDesc(UUID seekerId);

	List<NearbyAvailabilityWatch> findByEnabledTrue();

	Optional<NearbyAvailabilityWatch> findByIdAndSeekerId(UUID id, UUID seekerId);
}

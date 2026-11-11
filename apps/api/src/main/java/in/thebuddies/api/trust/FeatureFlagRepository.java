package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, UUID> {

	Optional<FeatureFlag> findByFlagKey(String flagKey);
	List<FeatureFlag> findAll();
}

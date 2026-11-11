package in.thebuddies.api.trust;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface BanAppealRepository extends JpaRepository<BanAppeal, UUID> {

	boolean existsByUserId(UUID userId);
}

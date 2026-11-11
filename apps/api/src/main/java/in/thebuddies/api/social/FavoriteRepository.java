package in.thebuddies.api.social;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {

	List<Favorite> findBySeekerIdOrderByCreatedAtDesc(UUID seekerId);

	List<Favorite> findByCompanionId(UUID companionId);

	Optional<Favorite> findBySeekerIdAndCompanionId(UUID seekerId, UUID companionId);

	boolean existsBySeekerIdAndCompanionId(UUID seekerId, UUID companionId);
}

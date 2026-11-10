package in.thebuddies.api.social;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface UserBlockRepository extends JpaRepository<UserBlock, UUID> {

	boolean existsByBlockerIdAndBlockedId(UUID blockerId, UUID blockedId);
}

package in.thebuddies.api.identity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {

	List<AuthSession> findByUserIdAndRevokedAtIsNull(UUID userId);

	Optional<AuthSession> findByTokenJti(String tokenJti);
}

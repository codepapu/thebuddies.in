package in.thebuddies.api.profile;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {

	Optional<UserAccount> findByEmailIgnoreCase(String email);

	Optional<UserAccount> findByTelegramId(String telegramId);

	List<UserAccount> findByStatusInAndDeleteAfterBefore(
		List<ProfileStatus> statuses,
		Instant cutoff);

	List<UserAccount> findByStatusInAndDeleteAfterIsNotNull(List<ProfileStatus> statuses);
}

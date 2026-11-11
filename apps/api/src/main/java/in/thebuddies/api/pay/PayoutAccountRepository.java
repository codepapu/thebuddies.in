package in.thebuddies.api.pay;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface PayoutAccountRepository extends JpaRepository<PayoutAccount, UUID> {

	Optional<PayoutAccount> findByUserId(UUID userId);
}

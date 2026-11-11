package in.thebuddies.api.pay;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface PayoutLedgerRepository extends JpaRepository<PayoutLedgerEntry, UUID> {

	List<PayoutLedgerEntry> findTop100ByUserIdOrderByCreatedAtDesc(UUID userId);
}

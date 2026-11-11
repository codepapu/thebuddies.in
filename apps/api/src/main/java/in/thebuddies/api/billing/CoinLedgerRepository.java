package in.thebuddies.api.billing;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface CoinLedgerRepository extends JpaRepository<CoinLedgerEntry, UUID> {

	List<CoinLedgerEntry> findTop100ByUserIdOrderByCreatedAtDesc(UUID userId);
}

package in.thebuddies.api.pay;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface InvoiceRecordRepository extends JpaRepository<InvoiceRecord, UUID> {

	List<InvoiceRecord> findTop100ByUserIdOrderByCreatedAtDesc(UUID userId);

	Optional<InvoiceRecord> findByIdAndUserId(UUID id, UUID userId);
}

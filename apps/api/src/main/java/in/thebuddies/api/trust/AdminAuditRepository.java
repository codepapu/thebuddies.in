package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface AdminAuditRepository extends JpaRepository<AdminAuditEntry, UUID> {

	List<AdminAuditEntry> findTop100ByOrderByCreatedAtDesc();
}

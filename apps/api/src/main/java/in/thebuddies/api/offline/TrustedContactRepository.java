package in.thebuddies.api.offline;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface TrustedContactRepository extends JpaRepository<TrustedContact, UUID> {

	List<TrustedContact> findByUserIdOrderByCreatedAtDesc(UUID userId);
}

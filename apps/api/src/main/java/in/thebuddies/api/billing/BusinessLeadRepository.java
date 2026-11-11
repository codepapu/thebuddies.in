package in.thebuddies.api.billing;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface BusinessLeadRepository extends JpaRepository<BusinessLead, UUID> {

	List<BusinessLead> findByStatusOrderByCreatedAtDesc(String status);
}

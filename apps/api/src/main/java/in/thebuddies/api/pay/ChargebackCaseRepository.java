package in.thebuddies.api.pay;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface ChargebackCaseRepository extends JpaRepository<ChargebackCase, UUID> {

	List<ChargebackCase> findTop100ByStatusOrderByCreatedAtDesc(String status);
}

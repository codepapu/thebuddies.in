package in.thebuddies.api.offline;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface SosAlertRepository extends JpaRepository<SosAlert, UUID> {
}

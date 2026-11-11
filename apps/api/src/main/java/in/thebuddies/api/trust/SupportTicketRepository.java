package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {

	List<SupportTicket> findByUserIdOrderByCreatedAtDesc(UUID userId);
}

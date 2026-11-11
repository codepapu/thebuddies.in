package in.thebuddies.api.call;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface CallAuditEventRepository extends JpaRepository<CallAuditEvent, UUID> {

	List<CallAuditEvent> findByBookingIdOrderByCreatedAtAsc(UUID bookingId);
}

package in.thebuddies.api.notify;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface AppNotificationRepository extends JpaRepository<AppNotification, UUID> {

	List<AppNotification> findTop100ByUserIdOrderByCreatedAtDesc(UUID userId);

	boolean existsByUserIdAndTypeAndBookingIdAndCreatedAtAfter(
		UUID userId, String type, UUID bookingId, Instant createdAt);
}

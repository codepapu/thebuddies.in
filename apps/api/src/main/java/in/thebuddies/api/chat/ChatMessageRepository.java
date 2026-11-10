package in.thebuddies.api.chat;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

	List<ChatMessage> findByBookingIdOrderByCreatedAtAsc(UUID bookingId);

	long countBySenderIdAndCreatedAtAfter(UUID senderId, java.time.Instant after);
}

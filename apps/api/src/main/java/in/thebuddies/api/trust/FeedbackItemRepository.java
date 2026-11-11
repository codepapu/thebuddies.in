package in.thebuddies.api.trust;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface FeedbackItemRepository extends JpaRepository<FeedbackItem, UUID> {
}

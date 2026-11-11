package in.thebuddies.api.availability;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface CompanionAvailabilityRepository extends JpaRepository<CompanionAvailability, UUID> {

	List<CompanionAvailability> findByUserIdOrderByDayOfWeekAscStartMinuteAsc(UUID userId);

	void deleteByUserId(UUID userId);
}

package in.thebuddies.api.social;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface ModerationReportRepository extends JpaRepository<ModerationReport, UUID> {
}

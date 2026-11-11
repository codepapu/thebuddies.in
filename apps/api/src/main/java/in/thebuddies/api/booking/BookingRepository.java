package in.thebuddies.api.booking;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * @author code.papu
 */
public interface BookingRepository extends JpaRepository<Booking, UUID> {

	List<Booking> findTop100BySeekerIdOrderByCreatedAtDesc(UUID seekerId);

	List<Booking> findTop100ByCompanionIdOrderByCreatedAtDesc(UUID companionId);

	List<Booking> findByCompanionIdOrderByCreatedAtDesc(UUID companionId);

	List<Booking> findByStatusAndAcceptDeadlineBefore(BookingStatus status, Instant cutoff);

	@Query("""
		select count(b) from Booking b
		where b.seekerId = :seekerId and b.status in :statuses
		""")
	long countBySeekerAndStatuses(@Param("seekerId") UUID seekerId, @Param("statuses") List<BookingStatus> statuses);

	@Query("""
		select count(b) from Booking b
		where b.companionId = :companionId and b.status in :statuses
		  and b.startsAt < :endsAt and b.endsAt > :startsAt
		""")
	long countOverlapping(
		@Param("companionId") UUID companionId,
		@Param("startsAt") Instant startsAt,
		@Param("endsAt") Instant endsAt,
		@Param("statuses") List<BookingStatus> statuses);

	@Query("""
		select count(b) from Booking b
		where b.companionId = :companionId
		  and b.status in :statuses
		  and b.startsAt >= :dayStart and b.startsAt < :dayEnd
		""")
	long countCompanionDay(
		@Param("companionId") UUID companionId,
		@Param("dayStart") Instant dayStart,
		@Param("dayEnd") Instant dayEnd,
		@Param("statuses") List<BookingStatus> statuses);
}

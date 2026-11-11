package in.thebuddies.api.profile;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * @author code.papu
 */
public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {

	Optional<UserAccount> findByEmailIgnoreCase(String email);

	Optional<UserAccount> findByTelegramId(String telegramId);

	List<UserAccount> findByStatusInAndDeleteAfterBefore(
		List<ProfileStatus> statuses,
		Instant cutoff);

	List<UserAccount> findByStatusInAndDeleteAfterIsNotNull(List<ProfileStatus> statuses);

	List<UserAccount> findByStatusOrderByCreatedAtDesc(ProfileStatus status);

	List<UserAccount> findByStatusAndCompanionEnabledTrueAndGhostModeFalseOrderByCreatedAtDesc(
		ProfileStatus status);

	List<UserAccount> findByStatusAndCompanionEnabledTrueAndGhostModeFalseAndCityIgnoreCaseOrderByCreatedAtDesc(
		ProfileStatus status,
		String city);

	@Query("""
		select u from UserAccount u
		where u.status = in.thebuddies.api.profile.ProfileStatus.VERIFIED
		  and u.companionEnabled = true
		  and u.ghostMode = false
		  and u.vacationPause = false
		  and u.suspended = false
		  and u.shadowBanned = false
		  and u.deletedAt is null
		  and u.serviceAreaLat is not null
		  and u.serviceAreaLng is not null
		""")
	List<UserAccount> findNearbyCandidates();

	long countBySuspendedTrue();

	@Query("""
		select u from UserAccount u
		where u.subscriptionGraceUntil is not null
		   or u.subscriptionPeriodEnd is not null
		""")
	List<UserAccount> findWithActiveSubscriptionSchedule();

	List<UserAccount> findTop50ByStatusAndCompanionEnabledTrueAndGhostModeFalseAndIdNotOrderByCreatedAtDesc(
		ProfileStatus status,
		UUID excludeId);
}

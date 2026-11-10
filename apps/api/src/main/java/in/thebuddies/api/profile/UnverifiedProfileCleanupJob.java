package in.thebuddies.api.profile;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Auto-delete unverified profiles after 24h (product lock).
 *
 * @author code.papu
 */
@Component
public class UnverifiedProfileCleanupJob {

	private static final Logger log = LoggerFactory.getLogger(UnverifiedProfileCleanupJob.class);

	private final UserAccountRepository userAccountRepository;

	public UnverifiedProfileCleanupJob(UserAccountRepository userAccountRepository) {
		this.userAccountRepository = userAccountRepository;
	}

	@Scheduled(fixedDelayString = "${app.profile.cleanup-interval-ms:900000}")
	@Transactional
	public void deleteExpiredUnverified() {
		Instant now = Instant.now();
		List<UserAccount> expired = userAccountRepository.findByStatusInAndDeleteAfterBefore(
			List.of(ProfileStatus.DRAFT, ProfileStatus.PENDING_REVIEW, ProfileStatus.REJECTED),
			now);
		if (expired.isEmpty()) {
			return;
		}
		for (UserAccount account : expired) {
			account.setStatus(ProfileStatus.DELETED);
			account.setDeleteAfter(null);
		}
		userAccountRepository.saveAll(expired);
		log.info("Marked {} unverified profiles as DELETED (24h rule)", expired.size());
	}
}

package in.thebuddies.api.profile;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import in.thebuddies.api.identity.OtpMailer;

/**
 * Auto-delete unverified profiles after 24h + verification reminders.
 *
 * @author code.papu
 */
@Component
public class UnverifiedProfileCleanupJob {

	private static final Logger log = LoggerFactory.getLogger(UnverifiedProfileCleanupJob.class);

	private final UserAccountRepository userAccountRepository;
	private final ProfileService profileService;
	private final OtpMailer mailer;

	public UnverifiedProfileCleanupJob(
		UserAccountRepository userAccountRepository,
		ProfileService profileService,
		OtpMailer mailer) {
		this.userAccountRepository = userAccountRepository;
		this.profileService = profileService;
		this.mailer = mailer;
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
			profileService.anonymizeDeleted(account);
		}
		log.info("Anonymized {} unverified profiles (24h rule)", expired.size());
	}

	@Scheduled(fixedDelayString = "${app.profile.reminder-interval-ms:600000}")
	@Transactional
	public void sendVerificationReminders() {
		List<UserAccount> open = userAccountRepository.findByStatusInAndDeleteAfterIsNotNull(
			List.of(ProfileStatus.DRAFT, ProfileStatus.PENDING_REVIEW, ProfileStatus.REJECTED));
		Instant now = Instant.now();
		for (UserAccount account : open) {
			if (account.getDeleteAfter() == null || account.getCreatedAt() == null) {
				continue;
			}
			long hoursLived = ChronoUnit.HOURS.between(account.getCreatedAt(), now);
			if (hoursLived >= 6 && !account.isReminder6hSent()) {
				mailer.sendNotice(
					account.getEmail(),
					"Verify your The Buddies profile",
					"Complete verification soon or your profile will be deleted within 24h of signup.");
				account.setReminder6hSent(true);
				log.info("Sent 6h verify reminder to {}", account.getEmail());
			}
			if (hoursLived >= 20 && !account.isReminder20hSent()) {
				mailer.sendNotice(
					account.getEmail(),
					"Last chance to verify — The Buddies",
					"Your unverified profile will be deleted in about 4 hours. Open the app and submit ID.");
				account.setReminder20hSent(true);
				log.info("Sent 20h verify reminder to {}", account.getEmail());
			}
		}
		userAccountRepository.saveAll(open);
	}
}

package in.thebuddies.api.billing;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Period-end apply + renewal reminder emails (via NotificationService).
 *
 * @author code.papu
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionJobs {

	private final SubscriptionService subscriptions;

	@Scheduled(cron = "0 15 * * * *")
	public void applyPeriodEnds() {
		int n = subscriptions.applyDueChanges();
		if (n > 0) {
			log.info("Applied {} subscription period-end / grace changes", n);
		}
	}

	@Scheduled(cron = "0 0 9 * * *")
	public void renewalReminders() {
		int n = subscriptions.sendRenewalReminders();
		if (n > 0) {
			log.info("Sent {} subscription renewal reminders", n);
		}
	}
}

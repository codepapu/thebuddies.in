package in.thebuddies.api.pay;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Drop stale pending payments; auto-release escrow after 72h.
 *
 * @author code.papu
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentJobs {

	private final PaymentService payments;
	private final EscrowService escrow;

	@Scheduled(fixedDelayString = "${app.payments.job-interval-ms:120000}")
	public void tick() {
		int expired = payments.dropExpiredPending();
		int released = escrow.autoReleaseDue();
		if (expired > 0 || released > 0) {
			log.info("P07 jobs: expiredPending={} autoReleased={}", expired, released);
		}
	}
}

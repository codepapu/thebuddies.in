package in.thebuddies.api.booking;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

/**
 * Auto-cancel pending bookings after 2h accept SLA.
 *
 * @author code.papu
 */
@Component
@RequiredArgsConstructor
public class BookingSlaJob {

	private final BookingService bookings;

	@Scheduled(fixedDelayString = "${app.booking.sla-interval-ms:120000}")
	public void expire() {
		bookings.expirePending();
	}
}

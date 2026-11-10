package in.thebuddies.api.booking;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Auto-cancel pending bookings after 2h accept SLA.
 *
 * @author code.papu
 */
@Component
public class BookingSlaJob {

	private final BookingService bookings;

	public BookingSlaJob(BookingService bookings) {
		this.bookings = bookings;
	}

	@Scheduled(fixedDelayString = "${app.booking.sla-interval-ms:120000}")
	public void expire() {
		bookings.expirePending();
	}
}

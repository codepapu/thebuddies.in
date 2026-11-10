package in.thebuddies.api.booking;

/**
 * Booking lifecycle states (P02).
 *
 * @author code.papu
 */
public enum BookingStatus {
	PENDING,
	ACCEPTED,
	IN_PROGRESS,
	COMPLETED,
	CANCELLED,
	NO_SHOW,
	DECLINED
}

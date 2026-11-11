package in.thebuddies.api.offline;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.profile.UserAccount;
import lombok.RequiredArgsConstructor;

/**
 * Offline booking policy gates (no circular service deps).
 *
 * @author code.papu
 */
@Component
@RequiredArgsConstructor
public class OfflineRules {

	private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

	@Value("${app.offline.night-curfew-start-hour:22}")
	private final int nightStartHour;

	@Value("${app.offline.night-curfew-end-hour:6}")
	private final int nightEndHour;

	@Value("${app.offline.overnight-block-start-hour:1}")
	private final int overnightStart;

	@Value("${app.offline.overnight-block-end-hour:5}")
	private final int overnightEnd;

	@Value("${app.offline.offline-unlock-online-sessions:2}")
	private final int offlineUnlockOnlineSessions;

	public void assertOfflineBookingAllowed(UserAccount seeker, UserAccount companion, Instant startsAt, int durationHours) {
		if (seeker.getBookingsCompleted() < offlineUnlockOnlineSessions
			&& seeker.getOfflineSessionsCompleted() == 0) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
				"Complete " + offlineUnlockOnlineSessions + " online sessions before first offline (trust ladder)");
		}
		ZonedDateTime z = startsAt.atZone(IST);
		int hour = z.getHour();
		if (inWindow(hour, overnightStart, overnightEnd)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No new in-person meets 1am–5am IST");
		}
		if (inWindow(hour, nightStartHour, nightEndHour)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Night curfew — no new offline meets in this window");
		}
		boolean firstMeet = companion.getOfflineSessionsCompleted() == 0 && seeker.getOfflineSessionsCompleted() == 0;
		if (firstMeet && durationHours > 2) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First-meet offline max 2 hours");
		}
	}

	public boolean isFirstMeet(UserAccount seeker, UserAccount companion) {
		return companion.getOfflineSessionsCompleted() == 0 && seeker.getOfflineSessionsCompleted() == 0;
	}

	private static boolean inWindow(int hour, int start, int end) {
		if (start == end) {
			return false;
		}
		if (start < end) {
			return hour >= start && hour < end;
		}
		return hour >= start || hour < end;
	}
}

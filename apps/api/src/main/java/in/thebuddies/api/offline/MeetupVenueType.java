package in.thebuddies.api.offline;

import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Public meetup venues only — residence banned.
 *
 * @author code.papu
 */
public final class MeetupVenueType {

	private static final Set<String> ALLOWED = Set.of(
		"MALL", "GYM", "METRO", "CAFE", "LIBRARY", "PARK", "TEMPLE", "AIRPORT", "RESTAURANT_PUBLIC", "COWORKING", "SPORTS_COURT");

	private static final Set<String> BANNED = Set.of(
		"HOME", "RESIDENCE", "PRIVATE_RESIDENCE", "HOTEL_ROOM", "APARTMENT", "PG");

	private MeetupVenueType() {
	}

	public static String requirePublic(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "meetupVenueType required for offline");
		}
		String code = raw.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
		if (BANNED.contains(code) || code.contains("HOME") || code.contains("HOTEL") || code.contains("PRIVATE")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Private residence / hotel meetup banned");
		}
		if (!ALLOWED.contains(code)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meetup venue must be public whitelist type");
		}
		return code;
	}
}

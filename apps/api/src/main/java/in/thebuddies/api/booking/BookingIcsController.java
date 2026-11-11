package in.thebuddies.api.booking;

import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import lombok.RequiredArgsConstructor;

/**
 * .ics download for a booking (IST-oriented UTC export).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/bookings/{id}/ics")
@RequiredArgsConstructor
public class BookingIcsController {

	private static final DateTimeFormatter ICS = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
		.withZone(ZoneOffset.UTC);

	private final BookingService bookings;
	private final TokenService tokens;

	@GetMapping
	public ResponseEntity<byte[]> ics(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		Booking b = bookings.requireParticipant(tokens.requireUserId(jwt), id);
		String summary = "The Buddies · " + b.getActivity();
		String loc = b.getMeetupName() == null ? "Online / public meetup" : b.getMeetupName();
		String body = """
			BEGIN:VCALENDAR
			VERSION:2.0
			PRODID:-//The Buddies//EN
			CALSCALE:GREGORIAN
			BEGIN:VEVENT
			UID:%s@thebuddies.in
			DTSTAMP:%s
			DTSTART:%s
			DTEND:%s
			SUMMARY:%s
			LOCATION:%s
			DESCRIPTION:Timezone Asia/Kolkata · platonic public meetup
			END:VEVENT
			END:VCALENDAR
			""".formatted(
			b.getId(),
			ICS.format(b.getCreatedAt()),
			ICS.format(b.getStartsAt()),
			ICS.format(b.getEndsAt()),
			summary.replace(",", "\\,"),
			loc.replace(",", "\\,"));
		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"booking-" + id + ".ics\"")
			.contentType(MediaType.parseMediaType("text/calendar"))
			.body(body.getBytes(StandardCharsets.UTF_8));
	}
}

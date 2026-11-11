package in.thebuddies.api.booking;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.booking.BookingService.CreateCommand;
import in.thebuddies.api.pay.EarningsPreviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Booking REST API (P02).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/bookings")
@Validated
@RequiredArgsConstructor
public class BookingController {

	private final BookingService bookings;
	private final TokenService tokens;
	private final EarningsPreviewService earnings;

	public record CreateBody(
		@NotNull UUID companionId,
		@NotBlank String activity,
		@NotBlank String startsAt,
		@Min(1) @Max(3) int durationHours,
		String mode,
		@Size(max = 1000) String notes,
		@Size(max = 250) String dressCode,
		@Size(max = 250) String dietaryNotes,
		@Size(max = 250) String fitnessNotes,
		String whoPays,
		Boolean waiveFee,
		boolean platonicAck,
		String meetupVenueType,
		@Size(max = 250) String meetupName,
		Double meetupLat,
		Double meetupLng,
		@Size(max = 512) String meetupPhotoKey,
		Integer bufferMinutes,
		Boolean instantBook) {
	}

	public record ReasonBody(
		@Size(max = 500) String reason,
		Boolean safety,
		Boolean forceMajeure,
		Boolean illness,
		Boolean compassion) {
	}

	public record RescheduleBody(@NotBlank String startsAt, Boolean rainCheck) {
	}

	public record OvertimeBody(@Min(30) @Max(60) int minutes) {
	}

	public record NoShowBody(@NotBlank String against) {
	}

	@GetMapping
	public List<Map<String, Object>> list(@AuthenticationPrincipal Jwt jwt) {
		UUID me = tokens.requireUserId(jwt);
		return bookings.listForUser(me).stream().map(bookings::toView).toList();
	}

	@GetMapping("/{id}")
	public Map<String, Object> get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return bookings.toView(bookings.requireParticipant(tokens.requireUserId(jwt), id));
	}

	@PostMapping
	public Map<String, Object> create(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated CreateBody body) {
		Booking b = bookings.request(tokens.requireUserId(jwt), new CreateCommand(
			body.companionId(),
			body.activity(),
			body.startsAt(),
			body.durationHours(),
			body.mode(),
			body.notes(),
			body.dressCode(),
			body.dietaryNotes(),
			body.fitnessNotes(),
			body.whoPays(),
			body.waiveFee(),
			body.platonicAck(),
			body.meetupVenueType(),
			body.meetupName(),
			body.meetupLat(),
			body.meetupLng(),
			body.meetupPhotoKey(),
			body.bufferMinutes(),
			body.instantBook()));
		return bookings.toView(b);
	}

	@PostMapping("/{id}/accept")
	public Map<String, Object> accept(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		Map<String, Object> view = bookings.toView(bookings.accept(tokens.requireUserId(jwt), id));
		Object amount = view.get("amountPaise");
		int paise = amount instanceof Number n ? n.intValue() : 0;
		if (paise >= 100) {
			view.put("youEarn", earnings.preview(paise, String.valueOf(view.get("whoPays"))));
		}
		return view;
	}

	@PostMapping("/{id}/decline")
	public Map<String, Object> decline(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		Booking b = bookings.decline(tokens.requireUserId(jwt), id);
		Map<String, Object> view = bookings.toView(b);
		view.put("alternates", bookings.suggestAlternates(b.getCompanionId(), b.getActivity()));
		return view;
	}

	@PostMapping("/{id}/cancel")
	public Map<String, Object> cancel(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) ReasonBody body) {
		return bookings.toView(bookings.cancel(
			tokens.requireUserId(jwt),
			id,
			body == null ? null : body.reason(),
			body != null && Boolean.TRUE.equals(body.safety()),
			body != null && Boolean.TRUE.equals(body.forceMajeure()),
			body != null && Boolean.TRUE.equals(body.illness()),
			body != null && Boolean.TRUE.equals(body.compassion())));
	}

	@PostMapping("/{id}/start")
	public Map<String, Object> start(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return bookings.toView(bookings.start(tokens.requireUserId(jwt), id));
	}

	@PostMapping("/{id}/complete")
	public Map<String, Object> complete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return bookings.toView(bookings.complete(tokens.requireUserId(jwt), id));
	}

	@PostMapping("/{id}/end-early")
	public Map<String, Object> endEarly(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody ReasonBody body) {
		return bookings.toView(bookings.endEarly(tokens.requireUserId(jwt), id, body.reason()));
	}

	@PostMapping("/{id}/no-show")
	public Map<String, Object> noShow(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated NoShowBody body) {
		return bookings.toView(bookings.markNoShow(tokens.requireUserId(jwt), id, body.against()));
	}

	@PostMapping("/{id}/reschedule")
	public Map<String, Object> reschedule(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated RescheduleBody body) {
		return bookings.toView(bookings.proposeReschedule(
			tokens.requireUserId(jwt), id, body.startsAt(), Boolean.TRUE.equals(body.rainCheck())));
	}

	@PostMapping("/{id}/reschedule/accept")
	public Map<String, Object> acceptReschedule(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return bookings.toView(bookings.acceptReschedule(tokens.requireUserId(jwt), id));
	}

	@PostMapping("/{id}/overtime")
	public Map<String, Object> overtime(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated OvertimeBody body) {
		return bookings.toView(bookings.proposeOvertime(tokens.requireUserId(jwt), id, body.minutes()));
	}

	@PostMapping("/{id}/overtime/accept")
	public Map<String, Object> acceptOvertime(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return bookings.toView(bookings.acceptOvertime(tokens.requireUserId(jwt), id));
	}
}

package in.thebuddies.api.availability;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.nearby.NearbyAvailabilityNotifyService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Weekly grid + blackouts + vacation pause (IST).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/me/availability")
@Validated
@RequiredArgsConstructor
public class AvailabilityController {

	private final CompanionAvailabilityRepository slots;
	private final CompanionBlackoutRepository blackouts;
	private final UserAccountRepository users;
	private final TokenService tokens;
	private final NearbyAvailabilityNotifyService nearbyAvailabilityNotify;

	public record SlotBody(
		@Min(1) @Max(7) int dayOfWeek,
		@Min(0) @Max(1439) int startMinute,
		@Min(1) @Max(1440) int endMinute) {
	}

	public record GridBody(List<SlotBody> slots) {
	}

	public record BlackoutBody(@NotBlank String startAt, @NotBlank String endAt, @Size(max = 250) String reason) {
	}

	public record PauseBody(@NotNull Boolean vacationPause) {
	}

	@GetMapping
	public Map<String, Object> get(@AuthenticationPrincipal Jwt jwt) {
		UUID me = tokens.requireUserId(jwt);
		UserAccount u = users.findById(me).orElseThrow();
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("timezone", "Asia/Kolkata");
		out.put("vacationPause", u.isVacationPause());
		out.put("slots", slots.findByUserIdOrderByDayOfWeekAscStartMinuteAsc(me).stream().map(s -> Map.of(
			"id", s.getId().toString(),
			"dayOfWeek", s.getDayOfWeek(),
			"startMinute", s.getStartMinute(),
			"endMinute", s.getEndMinute())).toList());
		out.put("blackouts", blackouts.findByUserIdOrderByStartAtAsc(me).stream().map(b -> Map.of(
			"id", b.getId().toString(),
			"startAt", b.getStartAt().toString(),
			"endAt", b.getEndAt().toString(),
			"reason", b.getReason() == null ? "" : b.getReason())).toList());
		return out;
	}

	@PutMapping
	@Transactional
	public Map<String, Object> replaceGrid(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated GridBody body) {
		UUID me = tokens.requireUserId(jwt);
		slots.deleteByUserId(me);
		if (body.slots() != null) {
			for (SlotBody s : body.slots()) {
				if (s.endMinute() <= s.startMinute()) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endMinute must be after startMinute");
				}
				CompanionAvailability row = new CompanionAvailability();
				row.setUserId(me);
				row.setDayOfWeek(s.dayOfWeek());
				row.setStartMinute(s.startMinute());
				row.setEndMinute(s.endMinute());
				slots.save(row);
			}
		}
		UserAccount meUser = users.findById(me).orElse(null);
		if (meUser != null && meUser.isCompanionEnabled() && meUser.isOnlineNow() && !meUser.isVacationPause()) {
			nearbyAvailabilityNotify.onCompanionBecameAvailable(me);
		}
		return get(jwt);
	}

	@PostMapping("/blackouts")
	@Transactional
	public Map<String, String> addBlackout(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated BlackoutBody body) {
		UUID me = tokens.requireUserId(jwt);
		CompanionBlackout b = new CompanionBlackout();
		b.setUserId(me);
		b.setStartAt(Instant.parse(body.startAt()));
		b.setEndAt(Instant.parse(body.endAt()));
		b.setReason(body.reason());
		blackouts.save(b);
		return Map.of("status", "saved", "id", b.getId().toString());
	}

	@PostMapping("/vacation")
	@Transactional
	public Map<String, Object> vacation(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated PauseBody body) {
		UUID me = tokens.requireUserId(jwt);
		UserAccount u = users.findById(me).orElseThrow();
		boolean wasPaused = u.isVacationPause();
		u.setVacationPause(Boolean.TRUE.equals(body.vacationPause()));
		users.save(u);
		if (wasPaused && !u.isVacationPause() && u.isCompanionEnabled() && u.isOnlineNow()) {
			nearbyAvailabilityNotify.onCompanionBecameAvailable(me);
		}
		return Map.of("vacationPause", u.isVacationPause(), "timezone", "Asia/Kolkata");
	}
}

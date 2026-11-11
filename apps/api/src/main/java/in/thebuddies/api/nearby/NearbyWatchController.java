package in.thebuddies.api.nearby;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Seeker watches for Nearby availability alerts (email / Telegram / in-app).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/me/nearby-watches")
@Validated
@RequiredArgsConstructor
public class NearbyWatchController {

	private final NearbyAvailabilityWatchRepository watches;
	private final UserAccountRepository users;
	private final TokenService tokens;

	public record WatchBody(
		@NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
		@NotNull @DecimalMin("-180") @DecimalMax("180") Double lng,
		@Size(max = 64) String activity) {
	}

	@GetMapping
	public List<Map<String, Object>> list(@AuthenticationPrincipal Jwt jwt) {
		UUID me = requireVerified(jwt);
		return watches.findBySeekerIdOrderByCreatedAtDesc(me).stream().map(this::view).toList();
	}

	@PostMapping
	@Transactional
	public Map<String, Object> create(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated WatchBody body) {
		UUID me = requireVerified(jwt);
		long active = watches.findBySeekerIdOrderByCreatedAtDesc(me).stream().filter(NearbyAvailabilityWatch::isEnabled).count();
		if (active >= 5) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max 5 active Nearby watches");
		}
		NearbyAvailabilityWatch w = new NearbyAvailabilityWatch();
		w.setSeekerId(me);
		w.setLat(body.lat());
		w.setLng(body.lng());
		w.setActivity(body.activity() == null || body.activity().isBlank()
			? null
			: body.activity().trim().toUpperCase(Locale.ROOT));
		w.setEnabled(true);
		w.setCreatedAt(Instant.now());
		watches.save(w);
		return view(w);
	}

	@DeleteMapping("/{id}")
	@Transactional
	public Map<String, String> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		UUID me = requireVerified(jwt);
		NearbyAvailabilityWatch w = watches.findByIdAndSeekerId(id, me)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Watch not found"));
		watches.delete(w);
		return Map.of("status", "deleted");
	}

	private UUID requireVerified(Jwt jwt) {
		UUID me = tokens.requireUserId(jwt);
		UserAccount u = users.findById(me)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		if (u.getStatus() != ProfileStatus.VERIFIED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verified seekers only");
		}
		return me;
	}

	private Map<String, Object> view(NearbyAvailabilityWatch w) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", w.getId().toString());
		m.put("lat", w.getLat());
		m.put("lng", w.getLng());
		m.put("activity", w.getActivity() == null ? "" : w.getActivity());
		m.put("enabled", w.isEnabled());
		m.put("lastNotifiedAt", w.getLastNotifiedAt() == null ? "" : w.getLastNotifiedAt().toString());
		m.put("createdAt", w.getCreatedAt().toString());
		m.put("channels", List.of("email", "telegram", "in-app"));
		return m;
	}
}

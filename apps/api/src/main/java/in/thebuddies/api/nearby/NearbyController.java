package in.thebuddies.api.nearby;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import lombok.RequiredArgsConstructor;

/**
 * Nearby discovery API (OSM/Leaflet client — no Google).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/nearby")
@RequiredArgsConstructor
public class NearbyController {

	private final NearbyService nearby;
	private final TokenService tokens;

	@GetMapping
	public Map<String, Object> search(
		@AuthenticationPrincipal Jwt jwt,
		@RequestParam double lat,
		@RequestParam double lng,
		@RequestParam(required = false) String activity,
		@RequestParam(required = false, defaultValue = "false") boolean nearMeNow,
		@RequestParam(required = false) Integer radiusKm) {
		UUID me = tokens.requireUserId(jwt);
		return nearby.search(me, lat, lng, activity, nearMeNow, radiusKm);
	}
}

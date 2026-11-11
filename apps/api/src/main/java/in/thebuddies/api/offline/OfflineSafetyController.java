package in.thebuddies.api.offline;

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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Offline meetup safety endpoints (P04).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1")
@Validated
@RequiredArgsConstructor
public class OfflineSafetyController {

	private final OfflineSafetyService offline;
	private final TokenService tokens;

	public record GeoBody(Double lat, Double lng) {
	}

	public record ShareBody(boolean consent, Double lat, Double lng) {
	}

	public record SosBody(@Size(max = 1000) String message, Double lat, Double lng) {
	}

	public record ContactBody(
		@NotBlank @Size(max = 120) String name,
		@NotBlank @Email String email,
		@Size(max = 32) String phoneHint) {
	}

	@PostMapping("/bookings/{id}/check-in")
	public Map<String, Object> checkIn(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) GeoBody body) {
		return offline.checkIn(
			tokens.requireUserId(jwt),
			id,
			body == null ? null : body.lat(),
			body == null ? null : body.lng());
	}

	@PostMapping("/bookings/{id}/check-out")
	public Map<String, Object> checkOut(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return offline.checkOut(tokens.requireUserId(jwt), id);
	}

	@PostMapping("/bookings/{id}/share-trip")
	public Map<String, Object> shareTrip(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated ShareBody body) {
		return offline.shareTrip(tokens.requireUserId(jwt), id, body.consent(), body.lat(), body.lng());
	}

	@GetMapping("/bookings/{id}/live-location")
	public Map<String, Object> live(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return offline.liveLocation(tokens.requireUserId(jwt), id);
	}

	@PostMapping("/bookings/{id}/sos")
	public Map<String, Object> sos(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) SosBody body) {
		return offline.triggerSos(
			tokens.requireUserId(jwt),
			id,
			body == null ? null : body.message(),
			body == null ? null : body.lat(),
			body == null ? null : body.lng());
	}

	@GetMapping("/me/trusted-contacts")
	public List<Map<String, Object>> contacts(@AuthenticationPrincipal Jwt jwt) {
		return offline.listContacts(tokens.requireUserId(jwt));
	}

	@PostMapping("/me/trusted-contacts")
	public Map<String, String> addContact(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated ContactBody body) {
		return offline.addContact(tokens.requireUserId(jwt), body.name(), body.email(), body.phoneHint());
	}
}

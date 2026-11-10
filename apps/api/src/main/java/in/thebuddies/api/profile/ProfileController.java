package in.thebuddies.api.profile;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Authenticated profile self-service.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/me")
@Validated
public class ProfileController {

	private final ProfileService profiles;
	private final TokenService tokens;

	public ProfileController(ProfileService profiles, TokenService tokens) {
		this.profiles = profiles;
		this.tokens = tokens;
	}

	public record UpdateProfileRequest(
		@NotBlank @Size(max = 120) String displayName) {
	}

	@GetMapping
	public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
		UUID id = tokens.requireUserId(jwt);
		return profiles.toView(profiles.requireUser(id));
	}

	@PutMapping
	public Map<String, Object> update(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated UpdateProfileRequest body) {
		UUID id = tokens.requireUserId(jwt);
		return profiles.toView(profiles.updateDisplayName(id, body.displayName()));
	}

	@PostMapping("/submit-verification")
	public ResponseEntity<Map<String, Object>> submit(@AuthenticationPrincipal Jwt jwt) {
		UUID id = tokens.requireUserId(jwt);
		return ResponseEntity.ok(profiles.toView(profiles.submitForReview(id)));
	}
}

package in.thebuddies.api.profile;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verified companions only — unverified never returned (P01 / Nearby prep).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/companions")
public class CompanionDirectoryController {

	private final ProfileService profiles;

	public CompanionDirectoryController(ProfileService profiles) {
		this.profiles = profiles;
	}

	@GetMapping
	public List<Map<String, Object>> list(
		@AuthenticationPrincipal Jwt jwt,
		@RequestParam(required = false) String city) {
		return profiles.listVerifiedCompanions(city).stream().map(profiles::toPublicCard).toList();
	}
}

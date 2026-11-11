package in.thebuddies.api.profile;

import java.time.LocalDate;
import java.util.List;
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

import in.thebuddies.api.identity.AuthSessionService;
import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.profile.ProfileService.ProfileUpdateCommand;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Authenticated profile self-service (P01).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/me")
@Validated
@RequiredArgsConstructor
public class ProfileController {

	private final ProfileService profiles;
	private final TokenService tokens;
	private final AuthSessionService sessions;

	public record UpdateProfileRequest(
		@Size(max = 120) String displayName,
		LocalDate dateOfBirth,
		@Size(max = 500) String bio,
		@Size(max = 64) String genderSelf,
		@Size(max = 120) String city,
		@Size(max = 500) String serviceLocalities,
		@Size(max = 500) String activities,
		@Size(max = 500) String skillsTags,
		@Size(max = 64) String modesOffered,
		Boolean seekerEnabled,
		Boolean companionEnabled,
		Boolean ghostMode,
		Boolean displayNamePrivacy,
		Boolean preferWomenCompanions,
		@Size(max = 32) String photoVisibility,
		@Size(max = 512) String portfolioUrl,
		Boolean termsAccepted,
		Boolean consentMarketing,
		Boolean consentVibe,
		@Size(max = 250) String languages,
		Boolean lastSeenVisible,
		@Size(max = 250) String autoReplyMessage,
		Double serviceAreaLat,
		Double serviceAreaLng,
		Integer hourlyRateInr,
		@Size(max = 8) String sBand,
		@Size(max = 500) String citiesServed,
		Boolean vacationPause,
		Boolean visitorMode,
		Boolean pwdFriendlyMeetup) {
	}

	public record VibeRequest(
		@Size(max = 4000) String answersJson,
		Boolean romanceIntent,
		Boolean companionFitnessOk,
		Boolean safetyHold,
		Boolean consentVibe) {
	}

	@GetMapping
	public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
		sessions.assertNotRevoked(jwt.getId());
		UUID id = tokens.requireUserId(jwt);
		return profiles.toView(profiles.requireUser(id));
	}

	@PutMapping
	public Map<String, Object> update(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated UpdateProfileRequest body) {
		sessions.assertNotRevoked(jwt.getId());
		UUID id = tokens.requireUserId(jwt);
		ProfileUpdateCommand cmd = new ProfileUpdateCommand(
			body.displayName(),
			body.dateOfBirth(),
			body.bio(),
			body.genderSelf(),
			body.city(),
			body.serviceLocalities(),
			body.activities(),
			body.skillsTags(),
			body.modesOffered(),
			body.seekerEnabled(),
			body.companionEnabled(),
			body.ghostMode(),
			body.displayNamePrivacy(),
			body.preferWomenCompanions(),
			body.photoVisibility(),
			body.portfolioUrl(),
			body.termsAccepted(),
			body.consentMarketing(),
			body.consentVibe(),
			body.languages(),
			body.lastSeenVisible(),
			body.autoReplyMessage(),
			body.serviceAreaLat(),
			body.serviceAreaLng(),
			body.hourlyRateInr(),
			body.sBand(),
			body.citiesServed(),
			body.vacationPause(),
			body.visitorMode(),
			body.pwdFriendlyMeetup());
		return profiles.toView(profiles.updateProfile(id, cmd));
	}

	@PostMapping("/submit-verification")
	public ResponseEntity<Map<String, Object>> submit(@AuthenticationPrincipal Jwt jwt) {
		sessions.assertNotRevoked(jwt.getId());
		UUID id = tokens.requireUserId(jwt);
		return ResponseEntity.ok(profiles.toView(profiles.submitForReview(id)));
	}

	@PostMapping("/vibe")
	public Map<String, Object> vibe(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated VibeRequest body) {
		sessions.assertNotRevoked(jwt.getId());
		UUID id = tokens.requireUserId(jwt);
		if (Boolean.TRUE.equals(body.consentVibe())) {
			profiles.updateProfile(id, new ProfileUpdateCommand(
				null, null, null, null, null, null, null, null, null,
				null, null, null, null, null, null, null, null, null, true,
				null, null, null, null, null, null, null, null, null, null, null));
		}
		return profiles.toView(profiles.saveVibe(
			id,
			body.answersJson() == null ? "{}" : body.answersJson(),
			Boolean.TRUE.equals(body.romanceIntent()),
			body.companionFitnessOk() == null || body.companionFitnessOk(),
			Boolean.TRUE.equals(body.safetyHold())));
	}

	@PostMapping("/training-quiz/pass")
	public Map<String, Object> passQuiz(@AuthenticationPrincipal Jwt jwt) {
		sessions.assertNotRevoked(jwt.getId());
		return profiles.toView(profiles.passTrainingQuiz(tokens.requireUserId(jwt)));
	}

	@PostMapping("/background-declaration")
	public Map<String, Object> background(@AuthenticationPrincipal Jwt jwt) {
		sessions.assertNotRevoked(jwt.getId());
		return profiles.toView(profiles.declareBackground(tokens.requireUserId(jwt)));
	}

	@GetMapping("/sessions")
	public List<Map<String, Object>> listSessions(@AuthenticationPrincipal Jwt jwt) {
		sessions.assertNotRevoked(jwt.getId());
		return sessions.listActive(tokens.requireUserId(jwt));
	}

	@PostMapping("/sessions/revoke-all")
	public Map<String, String> revokeAll(@AuthenticationPrincipal Jwt jwt) {
		sessions.assertNotRevoked(jwt.getId());
		sessions.revokeAll(tokens.requireUserId(jwt));
		return Map.of("message", "All sessions revoked");
	}
}

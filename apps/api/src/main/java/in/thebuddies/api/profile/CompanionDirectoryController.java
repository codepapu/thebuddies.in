package in.thebuddies.api.profile;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;

/**
 * Verified companions discovery with filters (P02).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/companions")
public class CompanionDirectoryController {

	private final ProfileService profiles;
	private final UserAccountRepository users;
	private final TokenService tokens;

	public CompanionDirectoryController(
		ProfileService profiles,
		UserAccountRepository users,
		TokenService tokens) {
		this.profiles = profiles;
		this.users = users;
		this.tokens = tokens;
	}

	@GetMapping
	public List<Map<String, Object>> list(
		@AuthenticationPrincipal Jwt jwt,
		@RequestParam(required = false) String city,
		@RequestParam(required = false) String activity,
		@RequestParam(required = false) String language,
		@RequestParam(required = false) Boolean onlineNow) {
		UUID me = tokens.requireUserId(jwt);
		UserAccount seeker = users.findById(me).orElse(null);
		boolean preferWomen = seeker != null && seeker.isPreferWomenCompanions();
		return profiles.listVerifiedCompanions(city).stream()
			.filter(u -> activity == null || activity.isBlank()
				|| (u.getActivities() != null && u.getActivities().toUpperCase(Locale.ROOT).contains(activity.toUpperCase(Locale.ROOT))))
			.filter(u -> language == null || language.isBlank()
				|| (u.getLanguages() != null && u.getLanguages().toLowerCase(Locale.ROOT).contains(language.toLowerCase(Locale.ROOT))))
			.filter(u -> onlineNow == null || !onlineNow || u.isOnlineNow())
			.map(u -> {
				Map<String, Object> card = profiles.toPublicCard(u);
				card.put("bio", u.getBio() == null ? "" : u.getBio());
				card.put("languages", u.getLanguages() == null ? "" : u.getLanguages());
				card.put("onlineNow", u.isOnlineNow());
				card.put("ratingPlaceholder", "New");
				card.put("responseTimeBadge", "Usually replies in <30 min");
				card.put("whyRecommended", why(seeker, u));
				if (preferWomen) {
					card.put("seekerPreferFilterActive", true);
				}
				return card;
			})
			.toList();
	}

	@GetMapping("/{id}")
	public Map<String, Object> detail(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		UserAccount u = users.findById(id)
			.filter(a -> a.getStatus() == ProfileStatus.VERIFIED)
			.filter(UserAccount::isCompanionEnabled)
			.orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
				org.springframework.http.HttpStatus.NOT_FOUND, "Companion not found"));
		Map<String, Object> card = profiles.toPublicCard(u);
		card.put("bio", u.getBio() == null ? "" : u.getBio());
		card.put("languages", u.getLanguages() == null ? "" : u.getLanguages());
		card.put("modesOffered", u.getModesOffered() == null ? "" : u.getModesOffered());
		card.put("sameDayPossible", true);
		card.put("sameDayHonestCopy", "Same-day first booking is possible — not guaranteed.");
		return card;
	}

	private static String why(UserAccount seeker, UserAccount companion) {
		StringBuilder sb = new StringBuilder();
		if (seeker != null && seeker.getCity() != null && seeker.getCity().equalsIgnoreCase(nullToEmpty(companion.getCity()))) {
			sb.append("Same city. ");
		}
		if (companion.getActivities() != null) {
			sb.append("Offers ").append(companion.getActivities()).append(". ");
		}
		if (companion.getLanguages() != null) {
			sb.append("Languages: ").append(companion.getLanguages()).append(".");
		}
		return sb.toString().isBlank() ? "Verified companion" : sb.toString().trim();
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}
}

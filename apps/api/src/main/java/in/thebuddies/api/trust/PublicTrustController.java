package in.thebuddies.api.trust;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Public help, status, waitlist, legal index (no auth).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/public")
@Validated
@RequiredArgsConstructor
public class PublicTrustController {

	private final TrustOpsService ops;

	public record WaitlistBody(@NotBlank @Email String email, @NotBlank @Size(max = 120) String city) {
	}

	@GetMapping("/help")
	public List<Map<String, Object>> help() {
		return ops.helpArticles();
	}

	@GetMapping("/status")
	public Map<String, Object> status() {
		return ops.statusPage();
	}

	@PostMapping("/city-waitlist")
	public Map<String, String> waitlist(@RequestBody @Validated WaitlistBody body) {
		return ops.joinWaitlist(body.email(), body.city());
	}

	@GetMapping("/legal-index")
	public Map<String, Object> legalIndex() {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("pages", List.of(
			"/legal/terms",
			"/legal/privacy",
			"/legal/community",
			"/legal/refunds",
			"/legal/companion-contractor",
			"/legal/cookies",
			"/legal/companion-conduct",
			"/legal/seeker-conduct"));
		m.put("grievanceEmail", "grievance@thebuddies.in");
		m.put("insuranceDisclaimer",
			"We’re a marketplace, not an employer, and we don’t cover what happens at the venue. Insurance partner and panic button are planned for a later version.");
		m.put("trademarkNote", "We don’t copy FRND or RentAFriend — our brand is The Buddies.");
		m.put("ageGate", "18+ only");
		return m;
	}

	@GetMapping("/changelog")
	public Map<String, Object> changelog() {
		return Map.of(
			"whatsNew", List.of(
				"Plans and in-app coins (closed-loop — not cash out)",
				"Nearby map plus offline meetup safety tools",
				"Trust tools: ratings, disputes, legal pages, data export"),
			"pwa", "Install from the browser first. App stores come later, with an 18+ rating questionnaire.");
	}
}

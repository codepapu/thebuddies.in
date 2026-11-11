package in.thebuddies.api.trust;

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
import in.thebuddies.api.profile.UserAccountRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Ratings, disputes, DPDP, support, promo, feedback (authenticated).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/trust")
@Validated
@RequiredArgsConstructor
public class TrustController {

	private final RatingService ratings;
	private final DisputeService disputes;
	private final DpdpService dpdp;
	private final TrustOpsService ops;
	private final TokenService tokens;
	private final UserAccountRepository users;
	private final FeatureFlagService flags;

	public record RateBody(
		@NotNull UUID bookingId,
		@Min(1) @Max(5) int stars,
		@Size(max = 1000) String reviewText,
		Boolean feltSafe) {
	}

	public record DisputeBody(
		@NotNull UUID bookingId,
		@NotBlank String reasonCode,
		@Size(max = 2000) String details,
		@Size(max = 512) String evidenceKey) {
	}

	public record PeerBody(@NotNull Boolean agree) {
	}

	public record SupportBody(
		@NotBlank @Email String email,
		@NotBlank String category,
		@NotBlank @Size(max = 200) String subject,
		@NotBlank @Size(max = 4000) String body) {
	}

	public record AppealBody(@NotBlank @Size(max = 2000) String reason) {
	}

	public record PromoBody(@NotBlank String code) {
	}

	public record FeedbackBody(@NotBlank String kind, @NotBlank @Size(max = 2000) String body) {
	}

	public record DeviceBody(@Size(max = 128) String fingerprintHint) {
	}

	@PostMapping("/ratings")
	public Map<String, Object> rate(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated RateBody body) {
		flags.assertNotMaintenance();
		return ratings.rate(tokens.requireUserId(jwt), body.bookingId(), body.stars(), body.reviewText(), body.feltSafe());
	}

	@GetMapping("/ratings/me")
	public List<Map<String, Object>> myRatings(@AuthenticationPrincipal Jwt jwt) {
		return ratings.forUser(tokens.requireUserId(jwt));
	}

	@PostMapping("/disputes")
	public Map<String, Object> dispute(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated DisputeBody body) {
		return disputes.open(tokens.requireUserId(jwt), body.bookingId(), body.reasonCode(), body.details(), body.evidenceKey());
	}

	@PostMapping("/disputes/{id}/peer")
	public Map<String, Object> peer(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated PeerBody body) {
		return disputes.peerResolve(tokens.requireUserId(jwt), id, Boolean.TRUE.equals(body.agree()));
	}

	@GetMapping("/me/export")
	public Map<String, Object> export(@AuthenticationPrincipal Jwt jwt) {
		return dpdp.export(tokens.requireUserId(jwt));
	}

	@PostMapping("/me/delete")
	public Map<String, String> delete(@AuthenticationPrincipal Jwt jwt) {
		return dpdp.deleteAccount(tokens.requireUserId(jwt));
	}

	@PostMapping("/support-tickets")
	public Map<String, String> support(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated SupportBody body) {
		return ops.supportTicket(tokens.requireUserId(jwt), body.email(), body.category(), body.subject(), body.body());
	}

	@PostMapping("/ban-appeals")
	public Map<String, String> appeal(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated AppealBody body) {
		return ops.banAppeal(tokens.requireUserId(jwt), body.reason());
	}

	@PostMapping("/promo/redeem")
	public Map<String, Object> promo(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated PromoBody body) {
		return ops.redeemPromo(tokens.requireUserId(jwt), body.code());
	}

	@PostMapping("/feedback")
	public Map<String, String> feedback(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated FeedbackBody body) {
		return ops.feedback(tokens.requireUserId(jwt), body.kind(), body.body());
	}

	@PostMapping("/me/device")
	public Map<String, String> device(@AuthenticationPrincipal Jwt jwt, @RequestBody DeviceBody body) {
		UUID me = tokens.requireUserId(jwt);
		users.findById(me).ifPresent(u -> {
			u.setDeviceFingerprintHint(body.fingerprintHint());
			users.save(u);
		});
		return Map.of("status", "saved");
	}
}

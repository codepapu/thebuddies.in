package in.thebuddies.api.trust;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Admin moderation, disputes, flags, promo, analytics.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/admin/trust")
@PreAuthorize("hasRole('ADMIN')")
@Validated
@RequiredArgsConstructor
public class AdminTrustController {

	private final AdminModerationService moderation;
	private final DisputeService disputes;
	private final FeatureFlagService flags;
	private final TrustOpsService ops;
	private final TokenService tokens;

	public record ReasonBody(@Size(max = 500) String reason) {
	}

	public record ShadowBody(@NotNull Boolean on) {
	}

	public record DecideBody(@NotBlank String decision, @Size(max = 1000) String note) {
	}

	public record FlagBody(@NotNull Boolean enabled) {
	}

	public record PromoCreateBody(@NotBlank String code, @Min(1) int coinAmount, @Min(1) int maxRedemptions) {
	}

	public record RewardBody(@NotNull UUID reporterId, @Min(1) @Max(20) int coins) {
	}

	@GetMapping("/reports")
	public List<Map<String, Object>> reports() {
		return moderation.reportQueue();
	}

	@PostMapping("/reports/{id}/close")
	public Map<String, Object> closeReport(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) ReasonBody body) {
		return moderation.closeReport(tokens.requireUserId(jwt), id, body == null ? null : body.reason());
	}

	@PostMapping("/users/{id}/warn")
	public Map<String, Object> warn(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) ReasonBody body) {
		return moderation.warn(tokens.requireUserId(jwt), id, body == null ? null : body.reason());
	}

	@PostMapping("/users/{id}/suspend")
	public Map<String, Object> suspend(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) ReasonBody body) {
		return moderation.suspend(tokens.requireUserId(jwt), id, body == null ? null : body.reason());
	}

	@PostMapping("/users/{id}/shadow-ban")
	public Map<String, Object> shadow(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated ShadowBody body) {
		return moderation.shadowBan(tokens.requireUserId(jwt), id, Boolean.TRUE.equals(body.on()));
	}

	@GetMapping("/disputes")
	public List<Map<String, Object>> disputeQueue() {
		return disputes.openQueue();
	}

	@PostMapping("/disputes/{id}/decide")
	public Map<String, Object> decide(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody @Validated DecideBody body) {
		return disputes.adminDecide(tokens.requireUserId(jwt), id, body.decision(), body.note());
	}

	@GetMapping("/flags")
	public List<Map<String, Object>> listFlags() {
		return flags.list();
	}

	@PostMapping("/flags/{key}")
	public Map<String, Object> setFlag(@PathVariable String key, @RequestBody @Validated FlagBody body) {
		return flags.set(key, Boolean.TRUE.equals(body.enabled()));
	}

	@PostMapping("/promo-codes")
	public Map<String, Object> promo(@RequestBody @Validated PromoCreateBody body) {
		return ops.createPromo(body.code(), body.coinAmount(), body.maxRedemptions());
	}

	@PostMapping("/fake-report-reward")
	public Map<String, Object> reward(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated RewardBody body) {
		return moderation.rewardFakeReport(tokens.requireUserId(jwt), body.reporterId(), body.coins());
	}

	@PostMapping("/ratings/{id}/hide")
	public Map<String, Object> hideRating(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		return moderation.hideRating(tokens.requireUserId(jwt), id);
	}

	@GetMapping("/audit")
	public List<Map<String, Object>> audit() {
		return moderation.auditLog();
	}

	@GetMapping("/analytics")
	public Map<String, Object> analytics() {
		return moderation.analyticsBasics();
	}
}

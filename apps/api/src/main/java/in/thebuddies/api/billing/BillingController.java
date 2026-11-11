package in.thebuddies.api.billing;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Plans, wallet, business lead, tips stub, earnings calculator.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/billing")
@Validated
@RequiredArgsConstructor
public class BillingController {

	private final SubscriptionService subscriptions;
	private final CoinWalletService coins;
	private final BusinessLeadRepository leads;
	private final TokenService tokens;
	private final UserAccountRepository users;

	public record ChangePlanBody(@NotBlank String tier) {
	}

	public record TipBody(@NotNull UUID toUserId, @Min(5) int amount) {
	}

	public record CapsBody(Integer dailyCoinCap, Integer weeklyCoinCap) {
	}

	public record BusinessLeadBody(
		@NotBlank @Size(max = 200) String companyName,
		@NotBlank @Email String contactEmail,
		@Size(max = 500) String cities,
		Integer monthlyHours,
		@Size(max = 2000) String notes) {
	}

	public record EarningsBody(
		@Min(1) int sessionsPerWeek,
		@Min(1) int hoursPerSession,
		@Min(1) int hourlyRateInr,
		@Min(0) @jakarta.validation.constraints.Max(50) int platformFeePercent) {
	}

	@GetMapping("/plans")
	public List<Map<String, Object>> plans() {
		return subscriptions.catalog();
	}

	@GetMapping("/me")
	public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
		return subscriptions.mySubscription(tokens.requireUserId(jwt));
	}

	@PostMapping("/me/change-plan")
	public Map<String, Object> change(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated ChangePlanBody body) {
		return subscriptions.changePlan(tokens.requireUserId(jwt), body.tier(), false);
	}

	@PostMapping("/me/cancel")
	public Map<String, Object> cancel(@AuthenticationPrincipal Jwt jwt) {
		return subscriptions.cancel(tokens.requireUserId(jwt));
	}

	@GetMapping("/me/wallet")
	public Map<String, Object> wallet(@AuthenticationPrincipal Jwt jwt) {
		return coins.walletView(tokens.requireUserId(jwt));
	}

	@PostMapping("/me/coin-caps")
	@Transactional
	public Map<String, Object> caps(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody CapsBody body) {
		UUID me = tokens.requireUserId(jwt);
		UserAccount u = users.findById(me).orElseThrow();
		u.setDailyCoinCap(body.dailyCoinCap());
		u.setWeeklyCoinCap(body.weeklyCoinCap());
		users.save(u);
		return coins.walletView(me);
	}

	@PostMapping("/me/tips")
	public Map<String, Object> tip(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated TipBody body) {
		return coins.tipStub(tokens.requireUserId(jwt), body.toUserId(), body.amount());
	}

	@PostMapping("/business-leads")
	@Transactional
	public Map<String, String> businessLead(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated BusinessLeadBody body) {
		UUID me = tokens.requireUserId(jwt);
		BusinessLead lead = new BusinessLead();
		lead.setUserId(me);
		lead.setCompanyName(body.companyName());
		lead.setContactEmail(body.contactEmail());
		lead.setCities(body.cities());
		lead.setMonthlyHours(body.monthlyHours());
		lead.setNotes(body.notes());
		leads.save(lead);
		return Map.of("status", "submitted", "id", lead.getId().toString(),
			"note", "Admin will send a custom quote — not self-serve Business slider");
	}

	@PostMapping("/earnings-calculator")
	public Map<String, Object> earnings(@RequestBody @Validated EarningsBody body) {
		int fee = body.platformFeePercent();
		int weeklyGross = body.sessionsPerWeek() * body.hoursPerSession() * body.hourlyRateInr();
		int weeklyNet = weeklyGross - (weeklyGross * fee / 100);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("weeklyGrossInr", weeklyGross);
		m.put("weeklyNetInr", weeklyNet);
		m.put("monthlyNetInr", weeklyNet * 4);
		m.put("disclaimer", "Illustrative only — not an income promise or guarantee");
		return m;
	}

	@GetMapping("/featured-policy")
	public Map<String, Object> featuredPolicy() {
		return Map.of(
			"label", "Featured",
			"darkPattern", false,
			"rule", "Admin-granted time-boxed boost; labeled on card; Silver S1–S2 remain discoverable in Nearby",
			"newCompanionBoostDays", 14);
	}
}

package in.thebuddies.api.billing;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Admin grant/comp subscription, coins, featured, S5 elite, business leads.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/admin/billing")
@PreAuthorize("hasRole('ADMIN')")
@Validated
@RequiredArgsConstructor
public class AdminBillingController {

	private final SubscriptionService subscriptions;
	private final CoinWalletService coins;
	private final BusinessLeadRepository leads;
	private final UserAccountRepository users;

	public record GrantSubBody(
		@NotBlank String tier,
		Integer seats,
		@Size(max = 2000) String slaNotes,
		String contractEnd) {
	}

	public record GrantCoinsBody(@Min(1) int amount, @Size(max = 250) String note) {
	}

	public record FeatureBody(@Min(1) int days) {
	}

	@PostMapping("/users/{id}/subscription")
	public Map<String, Object> grantSub(@PathVariable UUID id, @RequestBody @Validated GrantSubBody body) {
		Instant end = body.contractEnd() == null || body.contractEnd().isBlank()
			? null
			: Instant.parse(body.contractEnd());
		return subscriptions.adminGrant(id, body.tier(), body.seats(), body.slaNotes, end);
	}

	@PostMapping("/users/{id}/coins")
	public Map<String, Object> grantCoins(@PathVariable UUID id, @RequestBody @Validated GrantCoinsBody body) {
		coins.adminGrant(id, body.amount(), body.note());
		return coins.walletView(id);
	}

	@PostMapping("/users/{id}/feature")
	@Transactional
	public Map<String, Object> feature(@PathVariable UUID id, @RequestBody @Validated FeatureBody body) {
		UserAccount u = users.findById(id).orElseThrow();
		u.setFeaturedUntil(Instant.now().plus(body.days(), ChronoUnit.DAYS));
		users.save(u);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("userId", id.toString());
		m.put("featuredUntil", u.getFeaturedUntil().toString());
		m.put("labeled", true);
		return m;
	}

	@PostMapping("/users/{id}/s5-elite")
	@Transactional
	public Map<String, Object> s5Elite(@PathVariable UUID id) {
		UserAccount u = users.findById(id).orElseThrow();
		u.setS5EliteFlag(true);
		users.save(u);
		return Map.of("userId", id.toString(), "s5EliteFlag", true);
	}

	@PostMapping("/users/{id}/payment-failed")
	public Map<String, String> paymentFailed(@PathVariable UUID id) {
		subscriptions.markPaymentFailed(id);
		return Map.of("status", "grace_started");
	}

	@GetMapping("/business-leads")
	public List<Map<String, Object>> businessLeads() {
		return leads.findByStatusOrderByCreatedAtDesc("OPEN").stream().map(l -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", l.getId().toString());
			m.put("userId", l.getUserId() == null ? "" : l.getUserId().toString());
			m.put("companyName", l.getCompanyName());
			m.put("contactEmail", l.getContactEmail());
			m.put("cities", l.getCities() == null ? "" : l.getCities());
			m.put("monthlyHours", l.getMonthlyHours() == null ? 0 : l.getMonthlyHours());
			m.put("notes", l.getNotes() == null ? "" : l.getNotes());
			m.put("createdAt", l.getCreatedAt().toString());
			return m;
		}).toList();
	}

	@PostMapping("/jobs/apply-period-ends")
	public Map<String, Integer> applyPeriodEnds() {
		return Map.of("applied", subscriptions.applyDueChanges());
	}

	@PostMapping("/jobs/renewal-reminders")
	public Map<String, Integer> renewalReminders() {
		return Map.of("sent", subscriptions.sendRenewalReminders());
	}
}

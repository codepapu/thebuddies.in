package in.thebuddies.api.billing;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * Subscription lifecycle — upgrade immediate, downgrade/cancel at period end.
 * Payments stubbed until P07 (admin grant / self-serve stub).
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class SubscriptionService {

	private static final long PERIOD_DAYS = 30;

	private final UserAccountRepository users;
	private final SubscriptionEventRepository events;
	private final CoinWalletService coins;
	private final NotificationService notifications;

	@Transactional(readOnly = true)
	public List<Map<String, Object>> catalog() {
		List<Map<String, Object>> out = new ArrayList<>();
		for (PlanEntitlements p : PlanEntitlements.values()) {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("tier", p.name());
			m.put("radiusKm", p.radiusKm());
			m.put("bands", p.bands());
			m.put("maxOpenBookings", p.maxOpenBookings());
			m.put("voiceFreeMinutesPerDay", p.voiceFreeMinutesPerDay());
			m.put("videoFreeMinutesPerDay", p.videoFreeMinutesPerDay());
			m.put("instantBook", p.instantBook());
			m.put("upgradeCoinBonus", p.upgradeCoinBonus());
			m.put("payment", p == PlanEntitlements.BUSINESS ? "custom_quote" : "stub_until_p07");
			out.add(m);
		}
		return out;
	}

	@Transactional(readOnly = true)
	public Map<String, Object> mySubscription(UUID userId) {
		UserAccount u = require(userId);
		PlanEntitlements plan = PlanEntitlements.from(u.getSubscriptionTier());
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("tier", plan.name());
		m.put("pendingTier", u.getPendingSubscriptionTier() == null ? "" : u.getPendingSubscriptionTier());
		m.put("periodEnd", u.getSubscriptionPeriodEnd() == null ? "" : u.getSubscriptionPeriodEnd().toString());
		m.put("cancelAtPeriodEnd", u.isSubscriptionCancelAtPeriodEnd());
		m.put("graceUntil", u.getSubscriptionGraceUntil() == null ? "" : u.getSubscriptionGraceUntil().toString());
		m.put("entitlements", entitlementsMap(plan));
		m.put("premiumBadge", plan != PlanEntitlements.SILVER);
		m.put("prorationRule", "v1 full month on upgrade — no prorated credit");
		m.put("freeBrowse", "Verified users start on Silver (entry entitlements; Razorpay later)");
		return m;
	}

	@Transactional
	public Map<String, Object> changePlan(UUID userId, String targetTier, boolean adminForce) {
		UserAccount u = require(userId);
		PlanEntitlements current = PlanEntitlements.from(u.getSubscriptionTier());
		PlanEntitlements target = PlanEntitlements.from(targetTier);
		if (target == PlanEntitlements.BUSINESS && !adminForce) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Business is custom quote — submit /api/v1/billing/business-leads");
		}
		if (target == current && u.getPendingSubscriptionTier() == null && !u.isSubscriptionCancelAtPeriodEnd()) {
			return mySubscription(userId);
		}
		if (target.ordinal() > current.ordinal()) {
			applyImmediate(u, current, target, adminForce ? "ADMIN_UPGRADE" : "UPGRADE", "Upgrade immediate unlock");
			if (target.upgradeCoinBonus() > 0) {
				coins.credit(userId, target.upgradeCoinBonus(), "PROMO",
					target.name() + " upgrade coin bonus", null, true);
			}
			clampCompanionRateIfNeeded(u, target);
		} else if (target.ordinal() < current.ordinal()) {
			u.setPendingSubscriptionTier(target.name());
			u.setSubscriptionCancelAtPeriodEnd(false);
			ensurePeriod(u);
			users.save(u);
			record(u.getId(), current.name(), target.name(), "DOWNGRADE_SCHEDULED", "Applies at period end");
			notifications.notifyUser(userId, "SUB_DOWNGRADE", "Downgrade scheduled",
				"You keep " + current.name() + " until " + u.getSubscriptionPeriodEnd()
					+ ". Rates will clamp to " + target.name() + " bands then.",
				null);
		}
		return mySubscription(userId);
	}

	@Transactional
	public Map<String, Object> cancel(UUID userId) {
		UserAccount u = require(userId);
		ensurePeriod(u);
		u.setSubscriptionCancelAtPeriodEnd(true);
		u.setPendingSubscriptionTier("SILVER");
		users.save(u);
		record(u.getId(), u.getSubscriptionTier(), "SILVER", "CANCEL", "Benefits until period end");
		notifications.notifyUser(userId, "SUB_CANCEL", "Subscription cancel scheduled",
			"Benefits continue until " + u.getSubscriptionPeriodEnd(), null);
		return mySubscription(userId);
	}

	@Transactional
	public Map<String, Object> adminGrant(UUID userId, String tier, Integer seats, String slaNotes, Instant contractEnd) {
		UserAccount u = require(userId);
		PlanEntitlements from = PlanEntitlements.from(u.getSubscriptionTier());
		PlanEntitlements to = PlanEntitlements.from(tier);
		applyImmediate(u, from, to, "ADMIN_GRANT", "Admin/comp grant");
		if (to == PlanEntitlements.BUSINESS) {
			u.setBusinessSeats(seats == null ? 5 : seats);
			u.setBusinessContractStart(Instant.now());
			u.setBusinessContractEnd(contractEnd == null ? Instant.now().plus(365, ChronoUnit.DAYS) : contractEnd);
			u.setBusinessSlaNotes(slaNotes);
			users.save(u);
		}
		return mySubscription(userId);
	}

	@Transactional
	public void markPaymentFailed(UUID userId) {
		UserAccount u = require(userId);
		u.setSubscriptionGraceUntil(Instant.now().plus(3, ChronoUnit.DAYS));
		users.save(u);
		record(u.getId(), u.getSubscriptionTier(), u.getSubscriptionTier(), "PAYMENT_FAILED", "3-day grace");
		notifications.notifyUser(userId, "SUB_GRACE", "Payment failed — 3 day grace",
			"Update payment before grace ends or you will drop to Silver (P07).", null);
	}

	@Transactional
	public int applyDueChanges() {
		int n = 0;
		Instant now = Instant.now();
		for (UserAccount u : users.findWithActiveSubscriptionSchedule()) {
			if (u.getSubscriptionGraceUntil() != null && now.isAfter(u.getSubscriptionGraceUntil())) {
				PlanEntitlements from = PlanEntitlements.from(u.getSubscriptionTier());
				applyImmediate(u, from, PlanEntitlements.SILVER, "GRACE_EXPIRED", "Failed payment grace ended");
				u.setSubscriptionGraceUntil(null);
				users.save(u);
				clampCompanionRateIfNeeded(u, PlanEntitlements.SILVER);
				n++;
				continue;
			}
			if (u.getSubscriptionPeriodEnd() != null && now.isAfter(u.getSubscriptionPeriodEnd())) {
				if (u.isSubscriptionCancelAtPeriodEnd() || u.getPendingSubscriptionTier() != null) {
					PlanEntitlements from = PlanEntitlements.from(u.getSubscriptionTier());
					PlanEntitlements to = PlanEntitlements.from(
						u.getPendingSubscriptionTier() == null ? "SILVER" : u.getPendingSubscriptionTier());
					applyImmediate(u, from, to, "PERIOD_END", "Period end apply");
					u.setPendingSubscriptionTier(null);
					u.setSubscriptionCancelAtPeriodEnd(false);
					clampCompanionRateIfNeeded(u, to);
					n++;
				} else {
					ensurePeriod(u);
					users.save(u);
				}
			}
		}
		return n;
	}

	@Transactional
	public int sendRenewalReminders() {
		int n = 0;
		Instant now = Instant.now();
		Instant windowEnd = now.plus(3, ChronoUnit.DAYS);
		for (UserAccount u : users.findWithActiveSubscriptionSchedule()) {
			if (u.getSubscriptionPeriodEnd() == null) {
				continue;
			}
			if (!u.getSubscriptionPeriodEnd().isBefore(now)
				&& !u.getSubscriptionPeriodEnd().isAfter(windowEnd)
				&& PlanEntitlements.from(u.getSubscriptionTier()) != PlanEntitlements.SILVER) {
				notifications.notifyUser(u.getId(), "SUB_RENEWAL", "Renewal in 3 days",
					"Your " + u.getSubscriptionTier() + " period ends "
						+ u.getSubscriptionPeriodEnd() + " (payment stub until P07).",
					null);
				n++;
			}
		}
		return n;
	}

	@Transactional
	public void clampCompanionRateIfNeeded(UserAccount account, PlanEntitlements plan) {
		if (!account.isCompanionEnabled()) {
			return;
		}
		String band = account.getSBand();
		if (band != null && !band.isBlank() && !plan.bands().contains(band.toUpperCase(Locale.ROOT))) {
			String clamped = plan.bands().stream().sorted().reduce((a, b) -> b).orElse("S1");
			account.setSBand(clamped);
			users.save(account);
			notifications.notifyUser(account.getId(), "RATE_CLAMP", "Rate band clamped",
				"Your listing band moved to " + clamped + " after plan change to " + plan.name(), null);
		}
		if ("S5".equalsIgnoreCase(account.getSBand()) && !account.isS5EliteFlag()) {
			Double rating = account.getCompanionRatingAvg();
			if (rating == null || rating < 4.5) {
				account.setSBand("S4");
				users.save(account);
				notifications.notifyUser(account.getId(), "RATE_CLAMP", "S5 requires elite gate",
					"S5 needs rating ≥ 4.5 and admin elite flag — clamped to S4.", null);
			}
		}
	}

	private void applyImmediate(UserAccount u, PlanEntitlements from, PlanEntitlements to, String type, String note) {
		u.setSubscriptionTier(to.name());
		u.setPendingSubscriptionTier(null);
		u.setSubscriptionCancelAtPeriodEnd(false);
		u.setSubscriptionPeriodEnd(Instant.now().plus(PERIOD_DAYS, ChronoUnit.DAYS));
		users.save(u);
		record(u.getId(), from.name(), to.name(), type, note);
		notifications.notifyUser(u.getId(), "SUB_CHANGE", "Plan updated: " + to.name(),
			note + " — Nearby " + to.radiusKm() + " km · bands " + to.bands(), null);
	}

	private void ensurePeriod(UserAccount u) {
		if (u.getSubscriptionPeriodEnd() == null || u.getSubscriptionPeriodEnd().isBefore(Instant.now())) {
			u.setSubscriptionPeriodEnd(Instant.now().plus(PERIOD_DAYS, ChronoUnit.DAYS));
		}
	}

	private void record(UUID userId, String from, String to, String type, String note) {
		SubscriptionEvent e = new SubscriptionEvent();
		e.setUserId(userId);
		e.setFromTier(from);
		e.setToTier(to);
		e.setEventType(type);
		e.setNote(note);
		e.setCreatedAt(Instant.now());
		events.save(e);
	}

	private static Map<String, Object> entitlementsMap(PlanEntitlements p) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("radiusKm", p.radiusKm());
		m.put("bands", p.bands());
		m.put("maxOpenBookings", p.maxOpenBookings());
		m.put("voiceFreeMinutesPerDay", p.voiceFreeMinutesPerDay());
		m.put("videoFreeMinutesPerDay", p.videoFreeMinutesPerDay());
		m.put("instantBook", p.instantBook());
		return m;
	}

	private UserAccount require(UUID id) {
		return users.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}
}

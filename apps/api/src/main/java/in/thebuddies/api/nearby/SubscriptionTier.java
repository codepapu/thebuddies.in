package in.thebuddies.api.nearby;

import java.util.Set;

import in.thebuddies.api.billing.PlanEntitlements;

/**
 * Nearby radius helper — delegates to {@link PlanEntitlements} (P05).
 *
 * @author code.papu
 */
public enum SubscriptionTier {
	SILVER,
	GOLD,
	PLATINUM,
	DIAMOND,
	BUSINESS;

	public int radiusKm() {
		return PlanEntitlements.from(name()).radiusKm();
	}

	public Set<String> bands() {
		return PlanEntitlements.from(name()).bands();
	}

	public SubscriptionTier next() {
		return valueOf(PlanEntitlements.from(name()).next().name());
	}

	public static SubscriptionTier from(String raw) {
		return valueOf(PlanEntitlements.from(raw).name());
	}
}

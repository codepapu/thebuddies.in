package in.thebuddies.api.nearby;

import java.util.Locale;
import java.util.Set;

/**
 * Stub tiers until P05 entitlements — radii locked from APPROVAL-AND-PRICING §3.5.
 *
 * @author code.papu
 */
public enum SubscriptionTier {
	SILVER(5, Set.of("S1", "S2")),
	GOLD(10, Set.of("S1", "S2", "S3")),
	PLATINUM(15, Set.of("S1", "S2", "S3", "S4")),
	DIAMOND(25, Set.of("S1", "S2", "S3", "S4", "S5")),
	BUSINESS(50, Set.of("S1", "S2", "S3", "S4", "S5"));

	private final int radiusKm;
	private final Set<String> bands;

	SubscriptionTier(int radiusKm, Set<String> bands) {
		this.radiusKm = radiusKm;
		this.bands = bands;
	}

	public int radiusKm() {
		return radiusKm;
	}

	public Set<String> bands() {
		return bands;
	}

	public SubscriptionTier next() {
		return switch (this) {
			case SILVER -> GOLD;
			case GOLD -> PLATINUM;
			case PLATINUM -> DIAMOND;
			case DIAMOND, BUSINESS -> BUSINESS;
		};
	}

	public static SubscriptionTier from(String raw) {
		if (raw == null || raw.isBlank()) {
			return SILVER;
		}
		try {
			return SubscriptionTier.valueOf(raw.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException ex) {
			return SILVER;
		}
	}
}

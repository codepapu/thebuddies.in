package in.thebuddies.api.billing;

import java.util.Locale;
import java.util.Set;

/**
 * Silver→Business feature matrix (APPROVAL-AND-PRICING §3).
 *
 * @author code.papu
 */
public enum PlanEntitlements {
	SILVER(5, Set.of("S1", "S2"), 3, 15, 0, false, 0),
	GOLD(10, Set.of("S1", "S2", "S3"), 5, 30, 15, false, 50),
	PLATINUM(15, Set.of("S1", "S2", "S3", "S4"), 8, 60, 30, false, 100),
	DIAMOND(25, Set.of("S1", "S2", "S3", "S4", "S5"), 12, 120, 60, true, 200),
	BUSINESS(50, Set.of("S1", "S2", "S3", "S4", "S5"), 50, 999, 999, true, 0);

	private final int radiusKm;
	private final Set<String> bands;
	private final int maxOpenBookings;
	private final int voiceFreeMinutesPerDay;
	private final int videoFreeMinutesPerDay;
	private final boolean instantBook;
	private final int upgradeCoinBonus;

	PlanEntitlements(
		int radiusKm,
		Set<String> bands,
		int maxOpenBookings,
		int voiceFreeMinutesPerDay,
		int videoFreeMinutesPerDay,
		boolean instantBook,
		int upgradeCoinBonus) {
		this.radiusKm = radiusKm;
		this.bands = bands;
		this.maxOpenBookings = maxOpenBookings;
		this.voiceFreeMinutesPerDay = voiceFreeMinutesPerDay;
		this.videoFreeMinutesPerDay = videoFreeMinutesPerDay;
		this.instantBook = instantBook;
		this.upgradeCoinBonus = upgradeCoinBonus;
	}

	public int radiusKm() {
		return radiusKm;
	}

	public Set<String> bands() {
		return bands;
	}

	public int maxOpenBookings() {
		return maxOpenBookings;
	}

	public int voiceFreeMinutesPerDay() {
		return voiceFreeMinutesPerDay;
	}

	public int videoFreeMinutesPerDay() {
		return videoFreeMinutesPerDay;
	}

	public boolean instantBook() {
		return instantBook;
	}

	public int upgradeCoinBonus() {
		return upgradeCoinBonus;
	}

	public PlanEntitlements next() {
		return switch (this) {
			case SILVER -> GOLD;
			case GOLD -> PLATINUM;
			case PLATINUM -> DIAMOND;
			case DIAMOND, BUSINESS -> BUSINESS;
		};
	}

	public boolean isAtLeast(PlanEntitlements other) {
		return ordinal() >= other.ordinal();
	}

	public static PlanEntitlements from(String raw) {
		if (raw == null || raw.isBlank()) {
			return SILVER;
		}
		try {
			return PlanEntitlements.valueOf(raw.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException ex) {
			return SILVER;
		}
	}
}

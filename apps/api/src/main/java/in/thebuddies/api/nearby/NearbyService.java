package in.thebuddies.api.nearby;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.billing.PlanEntitlements;
import in.thebuddies.api.booking.BookingRepository;
import in.thebuddies.api.booking.BookingStatus;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * Approx Nearby discovery by tier radius (P04).
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class NearbyService {

	private final UserAccountRepository users;
	private final BookingRepository bookings;

	@Transactional(readOnly = true)
	public Map<String, Object> search(
		UUID seekerId,
		double lat,
		double lng,
		String activity,
		boolean nearMeNow,
		Integer overrideRadiusKm) {
		UserAccount seeker = users.findById(seekerId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		if (seeker.getStatus() != ProfileStatus.VERIFIED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verified seekers only for Nearby");
		}
		PlanEntitlements plan = PlanEntitlements.from(seeker.getSubscriptionTier());
		SubscriptionTier tier = SubscriptionTier.from(seeker.getSubscriptionTier());
		int radius = overrideRadiusKm != null ? overrideRadiusKm : plan.radiusKm();
		List<Map<String, Object>> hits = new ArrayList<>();
		for (UserAccount u : users.findAll()) {
			if (u.getStatus() != ProfileStatus.VERIFIED) {
				continue;
			}
			if (!u.isCompanionEnabled() || u.isGhostMode() || u.isVacationPause()) {
				continue;
			}
			if (u.getId().equals(seekerId)) {
				continue;
			}
			if (u.getServiceAreaLat() == null || u.getServiceAreaLng() == null) {
				continue;
			}
			String companionBand = u.getSBand() == null || u.getSBand().isBlank() ? "S1" : u.getSBand().toUpperCase(Locale.ROOT);
			// Fairness: Silver still sees S1–S2; higher tiers unlock higher bands — never bury Silver
			if (!plan.bands().contains(companionBand)) {
				continue;
			}
			if (activity != null && !activity.isBlank()) {
				String act = activity.toUpperCase(Locale.ROOT);
				if (u.getActivities() == null || !u.getActivities().toUpperCase(Locale.ROOT).contains(act)) {
					continue;
				}
			}
			double dist = GeoMath.distanceKm(lat, lng, u.getServiceAreaLat(), u.getServiceAreaLng());
			if (dist > radius) {
				continue;
			}
			if (nearMeNow) {
				if (!u.isOnlineNow()) {
					continue;
				}
				if (!availableNext2h(u.getId())) {
					continue;
				}
			}
			double[] pin = GeoMath.approxPin(u.getServiceAreaLat(), u.getServiceAreaLng());
			Map<String, Object> card = new LinkedHashMap<>();
			card.put("id", u.getId().toString());
			card.put("displayName", u.isDisplayNamePrivacy()
				? (u.getDisplayName() == null ? "Buddy" : firstName(u.getDisplayName()))
				: (u.getDisplayName() == null ? "" : u.getDisplayName()));
			card.put("city", u.getCity() == null ? "" : u.getCity());
			card.put("activities", u.getActivities() == null ? "" : u.getActivities());
			card.put("approxLat", pin[0]);
			card.put("approxLng", pin[1]);
			card.put("distanceKm", Math.round(dist * 10) / 10.0);
			card.put("onlineNow", u.isOnlineNow());
			card.put("tier", u.getSubscriptionTier());
			card.put("sBand", u.getSBand() == null ? "" : u.getSBand());
			card.put("hourlyRateInr", u.getHourlyRateInr() == null ? 0 : u.getHourlyRateInr());
			card.put("premiumBadge", !"SILVER".equalsIgnoreCase(u.getSubscriptionTier()));
			card.put("featured", u.getFeaturedUntil() != null && u.getFeaturedUntil().isAfter(Instant.now()));
			card.put("newCompanionBoost", u.getNewCompanionBoostUntil() != null
				&& u.getNewCompanionBoostUntil().isAfter(Instant.now()));
			hits.add(card);
		}
		hits.sort(Comparator.comparingDouble(m -> (Double) m.get("distanceKm")));

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("radiusKm", radius);
		out.put("tier", tier.name());
		out.put("count", hits.size());
		out.put("pins", hits);
		out.put("privacyNote", "Approx area pins only — never home GPS");
		if (hits.isEmpty()) {
			SubscriptionTier next = tier.next();
			out.put("empty", true);
			out.put("expandRadiusKm", next.radiusKm());
			out.put("suggestUpgrade", next == tier ? null : next.name());
			out.put("emptyCopy", next == tier
				? "No companions in range — try another pin or activity"
				: "No one in " + radius + " km — expand to " + next.radiusKm() + " km or upgrade to " + next.name());
		}
		return out;
	}

	private boolean availableNext2h(UUID companionId) {
		Instant now = Instant.now();
		Instant window = now.plus(2, ChronoUnit.HOURS);
		long overlapping = bookings.countOverlapping(
			companionId, now, window,
			List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.IN_PROGRESS));
		return overlapping == 0;
	}

	private static String firstName(String name) {
		String t = name.trim();
		int sp = t.indexOf(' ');
		return sp < 0 ? t : t.substring(0, sp);
	}
}

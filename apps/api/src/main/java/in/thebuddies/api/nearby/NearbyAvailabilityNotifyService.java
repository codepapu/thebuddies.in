package in.thebuddies.api.nearby;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.thebuddies.api.booking.BookingRepository;
import in.thebuddies.api.booking.BookingStatus;
import in.thebuddies.api.notify.AppNotificationRepository;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import in.thebuddies.api.social.Favorite;
import in.thebuddies.api.social.FavoriteRepository;
import in.thebuddies.api.social.UserBlockRepository;
import lombok.RequiredArgsConstructor;

/**
 * Notifies seekers (email + Telegram + in-app) when a companion becomes available nearby.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class NearbyAvailabilityNotifyService {

	private static final String TYPE = "NEARBY_AVAILABLE";
	private static final long COOLDOWN_MINUTES = 60;

	private final NearbyAvailabilityWatchRepository watches;
	private final UserAccountRepository users;
	private final BookingRepository bookings;
	private final FavoriteRepository favorites;
	private final UserBlockRepository blocks;
	private final NotificationService notifications;
	private final AppNotificationRepository appNotifications;
	private final TelegramNoticeSender telegram;

	@Transactional
	public void onCompanionBecameAvailable(UUID companionId) {
		UserAccount companion = users.findById(companionId).orElse(null);
		if (companion == null || companion.getStatus() != ProfileStatus.VERIFIED) {
			return;
		}
		if (!companion.isCompanionEnabled() || companion.isGhostMode() || companion.isVacationPause()) {
			return;
		}
		if (!companion.isOnlineNow() || companion.getServiceAreaLat() == null || companion.getServiceAreaLng() == null) {
			return;
		}
		if (!availableNext2h(companionId)) {
			return;
		}

		String label = companion.getDisplayName() == null || companion.getDisplayName().isBlank()
			? "A companion"
			: companion.getDisplayName().trim();
		Instant cooldownCut = Instant.now().minus(COOLDOWN_MINUTES, ChronoUnit.MINUTES);
		Set<UUID> notified = new HashSet<>();

		for (NearbyAvailabilityWatch watch : watches.findByEnabledTrue()) {
			if (watch.getSeekerId().equals(companionId) || notified.contains(watch.getSeekerId())) {
				continue;
			}
			if (watch.getLastNotifiedAt() != null && watch.getLastNotifiedAt().isAfter(cooldownCut)) {
				continue;
			}
			UserAccount seeker = users.findById(watch.getSeekerId()).orElse(null);
			if (seeker == null || seeker.getStatus() != ProfileStatus.VERIFIED) {
				continue;
			}
			if (blockedEitherWay(watch.getSeekerId(), companionId)) {
				continue;
			}
			if (watch.getActivity() != null && !watch.getActivity().isBlank()) {
				String want = watch.getActivity().toUpperCase(Locale.ROOT);
				String have = companion.getActivities() == null ? "" : companion.getActivities().toUpperCase(Locale.ROOT);
				if (!have.contains(want)) {
					continue;
				}
			}
			SubscriptionTier tier = SubscriptionTier.from(seeker.getSubscriptionTier());
			double dist = GeoMath.distanceKm(
				watch.getLat(), watch.getLng(), companion.getServiceAreaLat(), companion.getServiceAreaLng());
			if (dist > tier.radiusKm()) {
				continue;
			}
			if (alreadyNotified(watch.getSeekerId(), companionId, cooldownCut)) {
				continue;
			}
			dispatch(seeker, companionId, label, dist, watch.getActivity());
			watch.setLastNotifiedAt(Instant.now());
			watches.save(watch);
			notified.add(watch.getSeekerId());
		}

		for (Favorite fav : favorites.findByCompanionId(companionId)) {
			UUID seekerId = fav.getSeekerId();
			if (notified.contains(seekerId) || seekerId.equals(companionId)) {
				continue;
			}
			if (blockedEitherWay(seekerId, companionId)) {
				continue;
			}
			UserAccount seeker = users.findById(seekerId).orElse(null);
			if (seeker == null || seeker.getStatus() != ProfileStatus.VERIFIED) {
				continue;
			}
			if (alreadyNotified(seekerId, companionId, cooldownCut)) {
				continue;
			}
			Double lat = seeker.getServiceAreaLat();
			Double lng = seeker.getServiceAreaLng();
			if (lat == null || lng == null) {
				lat = companion.getServiceAreaLat();
				lng = companion.getServiceAreaLng();
			}
			SubscriptionTier tier = SubscriptionTier.from(seeker.getSubscriptionTier());
			double dist = GeoMath.distanceKm(lat, lng, companion.getServiceAreaLat(), companion.getServiceAreaLng());
			if (dist > tier.radiusKm()) {
				continue;
			}
			dispatch(seeker, companionId, label, dist, null);
			notified.add(seekerId);
		}
	}

	private void dispatch(UserAccount seeker, UUID companionId, String label, double distKm, String activity) {
		String act = activity == null || activity.isBlank() ? "hangout" : activity;
		String title = "Nearby availability";
		String body = label + " is available near you (~" + Math.round(distKm * 10) / 10.0
			+ " km) for " + act + " — open Nearby to book (platonic only).";
		notifications.notifyChannels(seeker, TYPE, title, body, companionId);
		telegram.send(seeker.getTelegramId(), title + "\n" + body);
	}

	private boolean alreadyNotified(UUID seekerId, UUID companionId, Instant after) {
		return appNotifications.existsByUserIdAndTypeAndBookingIdAndCreatedAtAfter(
			seekerId, TYPE, companionId, after);
	}

	private boolean blockedEitherWay(UUID a, UUID b) {
		return blocks.existsByBlockerIdAndBlockedId(a, b) || blocks.existsByBlockerIdAndBlockedId(b, a);
	}

	private boolean availableNext2h(UUID companionId) {
		Instant now = Instant.now();
		Instant window = now.plus(2, ChronoUnit.HOURS);
		long overlapping = bookings.countOverlapping(
			companionId, now, window,
			List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.IN_PROGRESS));
		return overlapping == 0;
	}
}

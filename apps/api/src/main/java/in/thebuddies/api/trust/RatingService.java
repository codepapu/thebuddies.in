package in.thebuddies.api.trust;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.booking.Booking;
import in.thebuddies.api.booking.BookingRepository;
import in.thebuddies.api.booking.BookingStatus;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * Two-way ratings after COMPLETED bookings + NPS felt-safe.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class RatingService {

	private final BookingRatingRepository ratings;
	private final BookingRepository bookings;
	private final UserAccountRepository users;
	private final ContentKeywordFilter filter;
	private final NotificationService notifications;

	@Transactional
	public Map<String, Object> rate(UUID raterId, UUID bookingId, int stars, String reviewText, Boolean feltSafe) {
		if (stars < 1 || stars > 5) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "stars must be 1–5");
		}
		Booking b = bookings.findById(bookingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
		if (b.getStatus() != BookingStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can only rate COMPLETED bookings");
		}
		if (!raterId.equals(b.getSeekerId()) && !raterId.equals(b.getCompanionId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not a participant");
		}
		if (ratings.existsByBookingIdAndRaterId(bookingId, raterId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Already rated this booking");
		}
		UUID rateeId = raterId.equals(b.getSeekerId()) ? b.getCompanionId() : b.getSeekerId();
		String text = filter.scrubReview(reviewText);
		boolean needsMod = filter.needsReviewModeration(text);
		BookingRating r = new BookingRating();
		r.setBookingId(bookingId);
		r.setRaterId(raterId);
		r.setRateeId(rateeId);
		r.setStars(stars);
		r.setReviewText(text);
		r.setModerated(needsMod);
		r.setHidden(needsMod);
		r.setFeltSafe(feltSafe);
		r.setCreatedAt(Instant.now());
		ratings.save(r);
		recomputeAvg(rateeId);
		if (stars <= 2) {
			notifications.notifyUser(rateeId, "QUALITY_TIP", "Quality tip",
				"A recent rating was low — reply faster, confirm meetup pin, stay platonic & public.", null);
		}
		if (Boolean.FALSE.equals(feltSafe)) {
			notifications.notifyUser(rateeId, "NPS_UNSAFE", "Safety signal",
				"A participant marked a session as not feeling safe — admin may review.", bookingId);
		}
		Map<String, Object> out = view(r);
		out.put("note", needsMod ? "Review held for moderation" : "Thanks for rating");
		return out;
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> forUser(UUID rateeId) {
		return ratings.findTop100ByRateeIdAndHiddenFalseOrderByCreatedAtDesc(rateeId).stream().map(this::view).toList();
	}

	private void recomputeAvg(UUID rateeId) {
		List<BookingRating> list = ratings.findByRateeIdAndHiddenFalseOrderByCreatedAtDesc(rateeId);
		if (list.isEmpty()) {
			return;
		}
		double avg = list.stream().mapToInt(BookingRating::getStars).average().orElse(0);
		users.findById(rateeId).ifPresent(u -> {
			u.setCompanionRatingAvg(Math.round(avg * 10.0) / 10.0);
			users.save(u);
		});
	}

	private Map<String, Object> view(BookingRating r) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", r.getId().toString());
		m.put("bookingId", r.getBookingId().toString());
		m.put("stars", r.getStars());
		m.put("reviewText", r.isHidden() ? "" : (r.getReviewText() == null ? "" : r.getReviewText()));
		m.put("feltSafe", r.getFeltSafe());
		m.put("hidden", r.isHidden());
		m.put("createdAt", r.getCreatedAt().toString());
		return m;
	}
}

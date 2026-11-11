package in.thebuddies.api.chat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.booking.Booking;
import in.thebuddies.api.booking.BookingStatus;
import in.thebuddies.api.booking.BookingService;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.UserAccountRepository;
import in.thebuddies.api.trust.ContentKeywordFilter;
import lombok.RequiredArgsConstructor;

/**
 * Booking-scoped human chat (no AI). Soft leak detection for phone/UPI.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class ChatService {

	private static final Pattern LEAK = Pattern.compile(
		"(?i)(\\b\\d{10}\\b|upi|paytm|gpay|phonepe|whatsapp|instagram\\.com|@\\w+|pay outside)");

	private final ChatMessageRepository messages;
	private final BookingService bookings;
	private final UserAccountRepository users;
	private final SimpMessagingTemplate broker;
	private final ContentKeywordFilter keywords;
	private final NotificationService notifications;

	public Map<String, Object> toView(ChatMessage m) {
		Map<String, Object> v = new LinkedHashMap<>();
		v.put("id", m.getId().toString());
		v.put("bookingId", m.getBookingId().toString());
		v.put("senderId", m.getSenderId().toString());
		v.put("body", m.getBody());
		v.put("leakWarned", m.isLeakWarned());
		v.put("readAt", m.getReadAt() == null ? "" : m.getReadAt().toString());
		v.put("createdAt", m.getCreatedAt().toString());
		return v;
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> history(UUID userId, UUID bookingId) {
		bookings.requireParticipant(userId, bookingId);
		return messages.findByBookingIdOrderByCreatedAtAsc(bookingId).stream().map(this::toView).toList();
	}

	@Transactional
	public Map<String, Object> send(UUID senderId, UUID bookingId, String body) {
		Booking booking = bookings.requireParticipant(senderId, bookingId);
		if (booking.getStatus() != BookingStatus.ACCEPTED && booking.getStatus() != BookingStatus.IN_PROGRESS) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chat only for accepted/active bookings");
		}
		if (body == null || body.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty message");
		}
		if (body.length() > 2000) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message too long");
		}
		long today = messages.countBySenderIdAndCreatedAtAfter(senderId, Instant.now().truncatedTo(ChronoUnit.DAYS));
		if (today >= 200) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Chat rate limit");
		}
		if (keywords.isSolicitation(body)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message blocked by community keyword filter");
		}
		if (keywords.impliesMinor(body)) {
			users.findById(senderId).ifPresent(u -> {
				u.setSuspended(true);
				u.setSuspendReason("Chat implied under-18 — frozen for review");
				users.save(u);
			});
			notifications.notifyUser(senderId, "FREEZE", "Account frozen for review",
				"Chat content suggested a minor — support will review.", bookingId);
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account frozen for age-safety review");
		}
		boolean leak = LEAK.matcher(body).find();
		String sanitized = maskPhone(body);
		ChatMessage m = new ChatMessage();
		m.setBookingId(bookingId);
		m.setSenderId(senderId);
		m.setBody(sanitized);
		m.setLeakWarned(leak);
		m.setCreatedAt(Instant.now());
		m = messages.save(m);
		Map<String, Object> view = toView(m);
		if (leak) {
			view.put("warning", "Avoid sharing phone/UPI/off-platform contacts — stay in The Buddies.");
		}
		UUID otherId = senderId.equals(booking.getSeekerId()) ? booking.getCompanionId() : booking.getSeekerId();
		users.findById(otherId).ifPresent(other -> {
			if (other.getAutoReplyUntil() != null
				&& other.getAutoReplyUntil().isAfter(Instant.now())
				&& other.getAutoReplyMessage() != null
				&& !other.getAutoReplyMessage().isBlank()) {
				view.put("autoReply", other.getAutoReplyMessage());
			}
		});
		broker.convertAndSend("/topic/bookings/" + bookingId, view);
		return view;
	}

	@Transactional
	public void markRead(UUID userId, UUID bookingId, UUID messageId) {
		bookings.requireParticipant(userId, bookingId);
		messages.findById(messageId).ifPresent(m -> {
			if (m.getBookingId().equals(bookingId) && !m.getSenderId().equals(userId)) {
				m.setReadAt(Instant.now());
				messages.save(m);
			}
		});
	}

	private static String maskPhone(String body) {
		return body.replaceAll("\\b\\d{10}\\b", "**********");
	}
}

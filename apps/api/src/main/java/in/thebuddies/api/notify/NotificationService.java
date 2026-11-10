package in.thebuddies.api.notify;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.thebuddies.api.identity.OtpMailer;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;

/**
 * Email + in-app notifications (never SMS).
 *
 * @author code.papu
 */
@Service
public class NotificationService {

	private final AppNotificationRepository notifications;
	private final UserAccountRepository users;
	private final OtpMailer mailer;

	public NotificationService(
		AppNotificationRepository notifications,
		UserAccountRepository users,
		OtpMailer mailer) {
		this.notifications = notifications;
		this.users = users;
		this.mailer = mailer;
	}

	@Transactional
	public void notifyUser(UUID userId, String type, String title, String body, UUID bookingId) {
		AppNotification n = new AppNotification();
		n.setUserId(userId);
		n.setType(type);
		n.setTitle(title);
		n.setBody(body);
		n.setBookingId(bookingId);
		n.setCreatedAt(Instant.now());
		notifications.save(n);
		users.findById(userId).ifPresent(u -> mailer.sendNotice(u.getEmail(), title, body));
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> list(UUID userId) {
		return notifications.findByUserIdOrderByCreatedAtDesc(userId).stream()
			.map(n -> {
				Map<String, Object> m = new LinkedHashMap<>();
				m.put("id", n.getId().toString());
				m.put("type", n.getType());
				m.put("title", n.getTitle());
				m.put("body", n.getBody());
				m.put("bookingId", n.getBookingId() == null ? "" : n.getBookingId().toString());
				m.put("read", n.isReadFlag());
				m.put("createdAt", n.getCreatedAt().toString());
				return m;
			})
			.toList();
	}

	@Transactional
	public void markRead(UUID userId, UUID id) {
		notifications.findById(id).ifPresent(n -> {
			if (n.getUserId().equals(userId)) {
				n.setReadFlag(true);
				notifications.save(n);
			}
		});
	}

	public void touchPresence(UserAccount account) {
		account.setLastSeenAt(Instant.now());
		account.setOnlineNow(true);
		users.save(account);
	}
}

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

import in.thebuddies.api.billing.CoinWalletService;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import in.thebuddies.api.social.ModerationReport;
import in.thebuddies.api.social.ModerationReportRepository;
import lombok.RequiredArgsConstructor;

/**
 * Admin warn / suspend / shadow-ban + report queue + audit.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class AdminModerationService {

	private final UserAccountRepository users;
	private final ModerationReportRepository reports;
	private final AdminAuditRepository audits;
	private final NotificationService notifications;
	private final CoinWalletService coins;
	private final BookingRatingRepository ratings;

	@Transactional(readOnly = true)
	public List<Map<String, Object>> reportQueue() {
		return reports.findTop100ByStatusOrderByCreatedAtDesc("OPEN").stream()
			.map(r -> {
				Map<String, Object> m = new LinkedHashMap<>();
				m.put("id", r.getId().toString());
				m.put("reporterId", r.getReporterId().toString());
				m.put("targetUserId", r.getTargetUserId() == null ? "" : r.getTargetUserId().toString());
				m.put("bookingId", r.getBookingId() == null ? "" : r.getBookingId().toString());
				m.put("reason", r.getReason());
				m.put("details", r.getDetails() == null ? "" : r.getDetails());
				m.put("createdAt", r.getCreatedAt().toString());
				return m;
			})
			.toList();
	}

	@Transactional
	public Map<String, Object> warn(UUID adminId, UUID userId, String reason) {
		UserAccount u = require(userId);
		audit(adminId, "WARN", "USER", userId.toString(), reason);
		notifications.notifyUser(userId, "WARN", "Community warning",
			reason == null ? "Please follow Community Guidelines" : reason, null);
		return Map.of("status", "warned", "userId", userId.toString());
	}

	@Transactional
	public Map<String, Object> suspend(UUID adminId, UUID userId, String reason) {
		UserAccount u = require(userId);
		u.setSuspended(true);
		u.setSuspendReason(reason);
		u.setCompanionEnabled(false);
		users.save(u);
		audit(adminId, "SUSPEND", "USER", userId.toString(), reason);
		notifications.notifyUser(userId, "SUSPEND", "Account suspended",
			reason == null ? "Contact support to appeal (one appeal)" : reason, null);
		return Map.of("status", "suspended", "userId", userId.toString());
	}

	@Transactional
	public Map<String, Object> shadowBan(UUID adminId, UUID userId, boolean on) {
		UserAccount u = require(userId);
		u.setShadowBanned(on);
		users.save(u);
		audit(adminId, on ? "SHADOW_BAN" : "SHADOW_UNBAN", "USER", userId.toString(), null);
		return Map.of("status", on ? "shadow_banned" : "shadow_cleared", "userId", userId.toString());
	}

	@Transactional
	public Map<String, Object> closeReport(UUID adminId, UUID reportId, String note) {
		ModerationReport r = reports.findById(reportId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));
		r.setStatus("CLOSED");
		reports.save(r);
		audit(adminId, "CLOSE_REPORT", "REPORT", reportId.toString(), note);
		return Map.of("status", "closed");
	}

	@Transactional
	public Map<String, Object> rewardFakeReport(UUID adminId, UUID reporterId, int coinsAmount) {
		if (coinsAmount < 1 || coinsAmount > 20) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reward 1–20 coins");
		}
		coins.credit(reporterId, coinsAmount, "PROMO", "Fake-profile report reward", null, true);
		audit(adminId, "FAKE_REPORT_REWARD", "USER", reporterId.toString(), "coins=" + coinsAmount);
		return Map.of("status", "rewarded", "coins", coinsAmount);
	}

	@Transactional
	public Map<String, Object> hideRating(UUID adminId, UUID ratingId) {
		BookingRating r = ratings.findById(ratingId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rating not found"));
		r.setHidden(true);
		r.setModerated(true);
		ratings.save(r);
		audit(adminId, "HIDE_RATING", "RATING", ratingId.toString(), "outlier/revenge review");
		return Map.of("status", "hidden");
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> auditLog() {
		return audits.findTop100ByOrderByCreatedAtDesc().stream().map(a -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", a.getId().toString());
			m.put("adminId", a.getAdminId().toString());
			m.put("action", a.getAction());
			m.put("targetType", a.getTargetType());
			m.put("targetId", a.getTargetId() == null ? "" : a.getTargetId());
			m.put("detail", a.getDetail() == null ? "" : a.getDetail());
			m.put("createdAt", a.getCreatedAt().toString());
			return m;
		}).toList();
	}

	@Transactional(readOnly = true)
	public Map<String, Object> analyticsBasics() {
		long userCount = users.count();
		long openReports = reports.countByStatus("OPEN");
		long suspended = users.countBySuspendedTrue();
		return Map.of(
			"users", userCount,
			"openReports", openReports,
			"suspendedUsers", suspended,
			"note", "Funnel/verify SLA deepen later — basics only");
	}

	public void audit(UUID adminId, String action, String targetType, String targetId, String detail) {
		AdminAuditEntry e = new AdminAuditEntry();
		e.setAdminId(adminId);
		e.setAction(action);
		e.setTargetType(targetType);
		e.setTargetId(targetId);
		e.setDetail(detail);
		e.setCreatedAt(Instant.now());
		audits.save(e);
	}

	private UserAccount require(UUID id) {
		return users.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}
}

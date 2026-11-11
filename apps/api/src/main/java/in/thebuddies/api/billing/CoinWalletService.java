package in.thebuddies.api.billing;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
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
 * Closed-loop coins — not cash, not transferable, 6‑month expiry on credits.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class CoinWalletService {

	public static final int BOOKING_HOLD_COINS = 1;
	public static final int VOICE_15_MIN_COINS = 10;
	public static final int VIDEO_15_MIN_COINS = 25;
	public static final int GIFT_MIN_COINS = 5;
	public static final int REFERRAL_BONUS = 25;
	private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

	private final UserAccountRepository users;
	private final CoinLedgerRepository ledger;
	private final NotificationService notifications;

	@Transactional(readOnly = true)
	public Map<String, Object> walletView(UUID userId) {
		UserAccount u = require(userId);
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("balance", u.getCreditBalance());
		m.put("closedLoop", true);
		m.put("withdrawable", false);
		m.put("transferable", false);
		m.put("expiryNote", "Promo/admin credits expire in 6 months; wiped on account delete");
		m.put("dailyCap", u.getDailyCoinCap());
		m.put("weeklyCap", u.getWeeklyCoinCap());
		m.put("spendToday", u.getCoinSpendToday());
		m.put("spendWeek", u.getCoinSpendWeek());
		m.put("priceMatrix", Map.of(
			"bookingHold", BOOKING_HOLD_COINS,
			"voicePer15Min", VOICE_15_MIN_COINS,
			"videoPer15Min", VIDEO_15_MIN_COINS,
			"giftMin", GIFT_MIN_COINS));
		m.put("ledger", history(userId));
		return m;
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> history(UUID userId) {
		return ledger.findTop100ByUserIdOrderByCreatedAtDesc(userId).stream().map(e -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", e.getId().toString());
			m.put("type", e.getEntryType());
			m.put("amount", e.getAmount());
			m.put("balanceAfter", e.getBalanceAfter());
			m.put("reason", e.getReason());
			m.put("bookingId", e.getBookingId() == null ? "" : e.getBookingId().toString());
			m.put("expiresAt", e.getExpiresAt() == null ? "" : e.getExpiresAt().toString());
			m.put("createdAt", e.getCreatedAt().toString());
			return m;
		}).toList();
	}

	@Transactional
	public UserAccount credit(UUID userId, int amount, String type, String reason, UUID bookingId, boolean expireIn6Months) {
		if (amount <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Credit amount must be positive");
		}
		UserAccount u = require(userId);
		u.setCreditBalance(u.getCreditBalance() + amount);
		users.save(u);
		write(u, type, amount, reason, bookingId,
			expireIn6Months ? Instant.now().plus(180, ChronoUnit.DAYS) : null);
		return u;
	}

	@Transactional
	public UserAccount debit(UUID userId, int amount, String type, String reason, UUID bookingId) {
		if (amount <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debit amount must be positive");
		}
		UserAccount u = require(userId);
		rollCaps(u);
		assertCaps(u, amount);
		if (u.getCreditBalance() < amount) {
			throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Insufficient coins");
		}
		u.setCreditBalance(u.getCreditBalance() - amount);
		u.setCoinSpendToday(u.getCoinSpendToday() + amount);
		u.setCoinSpendWeek(u.getCoinSpendWeek() + amount);
		users.save(u);
		write(u, type, -amount, reason, bookingId, null);
		return u;
	}

	@Transactional
	public void holdForBooking(UUID seekerId, UUID bookingId) {
		debit(seekerId, BOOKING_HOLD_COINS, "HOLD", "Booking hold", bookingId);
	}

	@Transactional
	public void releaseHold(UUID seekerId, UUID bookingId, String reason) {
		credit(seekerId, BOOKING_HOLD_COINS, "RELEASE", reason, bookingId, false);
	}

	@Transactional
	public void adminGrant(UUID userId, int amount, String note) {
		UserAccount u = credit(userId, amount, "PROMO", note == null || note.isBlank() ? "Admin grant" : note, null, true);
		notifications.notifyUser(userId, "COIN_GRANT", "Coins added",
			amount + " coins credited to your closed-loop wallet (not cash).", null);
		users.save(u);
	}

	@Transactional
	public void maybeReferralReward(UUID seekerId) {
		UserAccount seeker = require(seekerId);
		if (seeker.isReferralRewarded() || seeker.getReferredByUserId() == null) {
			return;
		}
		if (seeker.getBookingsCompleted() < 1) {
			return;
		}
		seeker.setReferralRewarded(true);
		users.save(seeker);
		credit(seekerId, REFERRAL_BONUS, "REFERRAL", "Referral bonus after first completed booking", null, true);
		credit(seeker.getReferredByUserId(), REFERRAL_BONUS, "REFERRAL", "Referral reward", null, true);
		notifications.notifyUser(seekerId, "REFERRAL", "Referral bonus",
			REFERRAL_BONUS + " coins for your first completed booking.", null);
		notifications.notifyUser(seeker.getReferredByUserId(), "REFERRAL", "Referral reward",
			REFERRAL_BONUS + " coins — a friend completed their first booking.", null);
	}

	@Transactional
	public Map<String, Object> tipStub(UUID fromUserId, UUID toUserId, int amount) {
		if (amount < GIFT_MIN_COINS) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Min tip " + GIFT_MIN_COINS + " coins");
		}
		debit(fromUserId, amount, "TIP", "Tip (stub — host payout later)", null);
		credit(toUserId, amount, "TIP_EARN", "Tip received (host credits — payout later)", null, false);
		return Map.of(
			"status", "stub_ok",
			"note", "Coin tips stay closed-loop. For INR tips use POST /api/v1/payments/tips",
			"amount", amount);
	}

	private void write(UserAccount u, String type, int amount, String reason, UUID bookingId, Instant expiresAt) {
		CoinLedgerEntry e = new CoinLedgerEntry();
		e.setUserId(u.getId());
		e.setEntryType(type);
		e.setAmount(amount);
		e.setBalanceAfter(u.getCreditBalance());
		e.setReason(reason);
		e.setBookingId(bookingId);
		e.setExpiresAt(expiresAt);
		e.setCreatedAt(Instant.now());
		ledger.save(e);
	}

	private void rollCaps(UserAccount u) {
		LocalDate today = LocalDate.now(IST);
		String dayKey = today.toString();
		String weekKey = today.getYear() + "-W" + today.get(WeekFields.of(Locale.ROOT).weekOfWeekBasedYear());
		if (!dayKey.equals(u.getCoinSpendDayKey())) {
			u.setCoinSpendDayKey(dayKey);
			u.setCoinSpendToday(0);
		}
		if (!weekKey.equals(u.getCoinSpendWeekKey())) {
			u.setCoinSpendWeekKey(weekKey);
			u.setCoinSpendWeek(0);
		}
	}

	private void assertCaps(UserAccount u, int amount) {
		if (u.getDailyCoinCap() != null && u.getCoinSpendToday() + amount > u.getDailyCoinCap()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Daily coin spend cap reached");
		}
		if (u.getWeeklyCoinCap() != null && u.getCoinSpendWeek() + amount > u.getWeeklyCoinCap()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Weekly coin spend cap reached");
		}
	}

	private UserAccount require(UUID id) {
		return users.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}
}

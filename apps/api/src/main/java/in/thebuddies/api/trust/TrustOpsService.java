package in.thebuddies.api.trust;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.billing.CoinWalletService;
import in.thebuddies.api.identity.OtpMailer;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * Waitlist, promo codes, support tickets, ban appeals, feedback.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class TrustOpsService {

	private final CityWaitlistRepository waitlist;
	private final PromoCodeRepository promos;
	private final PromoRedemptionRepository redemptions;
	private final SupportTicketRepository tickets;
	private final BanAppealRepository appeals;
	private final FeedbackItemRepository feedback;
	private final HelpArticleRepository articles;
	private final UserAccountRepository users;
	private final CoinWalletService coins;
	private final OtpMailer mailer;
	private final FeatureFlagService flags;

	@Transactional
	public Map<String, String> joinWaitlist(String email, String city) {
		String e = email.trim().toLowerCase(Locale.ROOT);
		String c = city.trim();
		if (!waitlist.existsByEmailIgnoreCaseAndCityIgnoreCase(e, c)) {
			CityWaitlistEntry row = new CityWaitlistEntry();
			row.setEmail(e);
			row.setCity(c);
			row.setCreatedAt(Instant.now());
			waitlist.save(row);
			mailer.sendNotice(e, "The Buddies city waitlist", "You're on the waitlist for " + c + ".");
		}
		return Map.of("status", "joined", "city", c);
	}

	@Transactional
	public Map<String, Object> redeemPromo(UUID userId, String code) {
		PromoCode p = promos.findByCodeIgnoreCase(code.trim())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid promo"));
		if (!p.isActive() || p.getRedemptions() >= p.getMaxRedemptions()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Promo exhausted");
		}
		if (redemptions.existsByPromoIdAndUserId(p.getId(), userId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Already redeemed");
		}
		p.setRedemptions(p.getRedemptions() + 1);
		promos.save(p);
		PromoRedemption r = new PromoRedemption();
		r.setPromoId(p.getId());
		r.setUserId(userId);
		r.setCreatedAt(Instant.now());
		redemptions.save(r);
		coins.credit(userId, p.getCoinAmount(), "PROMO", "Promo " + p.getCode(), null, true);
		return Map.of("status", "redeemed", "coins", p.getCoinAmount());
	}

	@Transactional
	public Map<String, Object> createPromo(String code, int amount, int max) {
		PromoCode p = new PromoCode();
		p.setCode(code.trim().toUpperCase(Locale.ROOT));
		p.setCoinAmount(amount);
		p.setMaxRedemptions(max);
		p.setCreatedAt(Instant.now());
		promos.save(p);
		return Map.of("code", p.getCode(), "coinAmount", amount, "maxRedemptions", max);
	}

	@Transactional
	public Map<String, String> supportTicket(UUID userId, String email, String category, String subject, String body) {
		SupportTicket t = new SupportTicket();
		t.setUserId(userId);
		t.setEmail(email);
		t.setCategory(category);
		t.setSubject(subject);
		t.setBody(body);
		t.setCreatedAt(Instant.now());
		tickets.save(t);
		mailer.sendNotice(email, "Support ticket received", "We got: " + subject);
		mailer.sendNotice("grievance@thebuddies.in", "New support ticket", subject + "\n\n" + body);
		return Map.of("status", "open", "id", t.getId().toString());
	}

	@Transactional
	public Map<String, String> banAppeal(UUID userId, String reason) {
		UserAccount u = users.findById(userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		if (!u.isSuspended()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account is not suspended");
		}
		if (u.isBanAppealUsed() || appeals.existsByUserId(userId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "One appeal only");
		}
		BanAppeal a = new BanAppeal();
		a.setUserId(userId);
		a.setReason(reason);
		a.setCreatedAt(Instant.now());
		appeals.save(a);
		u.setBanAppealUsed(true);
		users.save(u);
		return Map.of("status", "submitted", "id", a.getId().toString());
	}

	@Transactional
	public Map<String, String> feedback(UUID userId, String kind, String body) {
		FeedbackItem f = new FeedbackItem();
		f.setUserId(userId);
		f.setKind(kind == null ? "FEEDBACK" : kind.toUpperCase(Locale.ROOT));
		f.setBody(body);
		f.setCreatedAt(Instant.now());
		feedback.save(f);
		return Map.of("status", "received");
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> helpArticles() {
		return articles.findByPublishedTrueOrderByCategoryAscTitleAsc().stream().map(a -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("slug", a.getSlug());
			m.put("title", a.getTitle());
			m.put("category", a.getCategory());
			m.put("body", a.getBody());
			return m;
		}).toList();
	}

	@Transactional(readOnly = true)
	public Map<String, Object> statusPage() {
		boolean maint = flags.list().stream()
			.anyMatch(f -> "MAINTENANCE_MODE".equals(f.get("key")) && Boolean.TRUE.equals(f.get("enabled")));
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("brand", "The Buddies");
		m.put("status", maint ? "MAINTENANCE" : "OK");
		m.put("flags", flags.list());
		m.put("backupRetention", "We keep daily database backups for 30 days.");
		m.put("companyEntityNote", "Public UPI payouts wait until the company entity is ready — that also blocks P07 pay go-live.");
		return m;
	}
}

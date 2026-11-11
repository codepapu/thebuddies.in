package in.thebuddies.api.pay;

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

import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * PAN + UPI/bank KYC before first payout. Penny-drop stub until funded.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class PayoutKycService {

	private final PayoutAccountRepository accounts;
	private final PayoutLedgerRepository ledger;
	private final UserAccountRepository users;
	private final PaymentProperties props;

	@Transactional(readOnly = true)
	public Map<String, Object> me(UUID userId) {
		UserAccount u = users.findById(userId).orElseThrow();
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("payoutBalancePaise", u.getPayoutBalancePaise());
		m.put("minPayoutPaise", props.getMinPayoutPaise());
		m.put("schedule", u.getPayoutSchedule());
		m.put("verified", u.isPayoutAccountVerified());
		m.put("panLast4", u.getPanLast4() == null ? "" : u.getPanLast4());
		m.put("upi", u.getPayoutUpi() == null ? "" : u.getPayoutUpi());
		m.put("marketplaceNote", "The Buddies is a marketplace, not your employer.");
		accounts.findByUserId(userId).ifPresent(a -> {
			m.put("pennyDropStatus", a.getPennyDropStatus());
			m.put("ifsc", a.getIfsc() == null ? "" : a.getIfsc());
		});
		return m;
	}

	@Transactional
	public Map<String, Object> submitKyc(UUID userId, String pan, String upi, String ifsc, String schedule) {
		if (pan == null || pan.length() < 10) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PAN required");
		}
		if (upi == null || !upi.contains("@")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "UPI VPA required");
		}
		String panNorm = pan.trim().toUpperCase(Locale.ROOT);
		String last4 = panNorm.substring(panNorm.length() - 4);
		PayoutAccount a = accounts.findByUserId(userId).orElseGet(PayoutAccount::new);
		a.setUserId(userId);
		a.setPanHash(PaymentService.sha256(panNorm));
		a.setPanLast4(last4);
		a.setUpiVpa(upi.trim().toLowerCase(Locale.ROOT));
		a.setIfsc(ifsc == null ? null : ifsc.trim().toUpperCase(Locale.ROOT));
		a.setSchedule(schedule == null || schedule.isBlank() ? "WEEKLY" : schedule.toUpperCase(Locale.ROOT));
		if (!List.of("INSTANT", "WEEKLY").contains(a.getSchedule())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "schedule must be INSTANT or WEEKLY");
		}
		a.setPennyDropStatus(props.liveCheckoutAllowed() ? "PENDING" : "STUB_OK");
		a.setVerified(!props.liveCheckoutAllowed() || "STUB_OK".equals(a.getPennyDropStatus()));
		a.setUpdatedAt(Instant.now());
		if (a.getCreatedAt() == null) {
			a.setCreatedAt(Instant.now());
		}
		accounts.save(a);
		UserAccount u = users.findById(userId).orElseThrow();
		u.setPanLast4(last4);
		u.setPayoutUpi(a.getUpiVpa());
		u.setPayoutSchedule(a.getSchedule());
		u.setPayoutAccountVerified(a.isVerified());
		users.save(u);
		return me(userId);
	}

	@Transactional
	public Map<String, Object> requestPayout(UUID userId) {
		UserAccount u = users.findById(userId).orElseThrow();
		if (!u.isPayoutAccountVerified()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Complete payout KYC first");
		}
		if (u.getPayoutBalancePaise() < props.getMinPayoutPaise()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Below min payout ₹" + (props.getMinPayoutPaise() / 100));
		}
		if (!props.isCompanyEntityReady()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Company entity + CA/lawyer gate blocks live UPI payouts");
		}
		long amount = u.getPayoutBalancePaise();
		u.setPayoutBalancePaise(0);
		users.save(u);
		PayoutLedgerEntry e = new PayoutLedgerEntry();
		e.setUserId(userId);
		e.setAmountPaise((int) amount);
		e.setEntryType("PAYOUT_REQUEST");
		e.setNote(u.getPayoutSchedule() + " — equal rules all genders");
		e.setCreatedAt(Instant.now());
		ledger.save(e);
		return Map.of(
			"status", props.liveCheckoutAllowed() ? "QUEUED" : "STUB_QUEUED",
			"amountPaise", amount,
			"schedule", u.getPayoutSchedule());
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> statement(UUID userId) {
		return ledger.findTop100ByUserIdOrderByCreatedAtDesc(userId).stream().map(e -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("id", e.getId().toString());
			m.put("amountPaise", e.getAmountPaise());
			m.put("type", e.getEntryType());
			m.put("note", e.getNote() == null ? "" : e.getNote());
			m.put("createdAt", e.getCreatedAt().toString());
			return m;
		}).toList();
	}

	@Transactional(readOnly = true)
	public String taxCsv(UUID userId) {
		StringBuilder sb = new StringBuilder("id,type,amount_paise,note,created_at\n");
		for (PayoutLedgerEntry e : ledger.findTop100ByUserIdOrderByCreatedAtDesc(userId)) {
			sb.append(e.getId()).append(',')
				.append(e.getEntryType()).append(',')
				.append(e.getAmountPaise()).append(',')
				.append('"').append(e.getNote() == null ? "" : e.getNote().replace("\"", "'")).append('"').append(',')
				.append(e.getCreatedAt()).append('\n');
		}
		return sb.toString();
	}
}

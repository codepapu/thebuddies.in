package in.thebuddies.api.pay;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.OtpMailer;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Optional SMS OTP add-on. Email/Google/Telegram stay primary — never removed.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OptionalSmsService {

	private final PaymentProperties props;
	private final UserAccountRepository users;
	private final OtpMailer mailer;
	private final AtomicInteger sentToday = new AtomicInteger();
	private final ConcurrentHashMap<String, String> codes = new ConcurrentHashMap<>();

	@Transactional(readOnly = true)
	public Map<String, Object> status() {
		return Map.of(
			"smsEnabled", props.isSmsEnabled(),
			"provider", props.getSmsProvider(),
			"budgetCapPerDay", props.getSmsBudgetCapPerDay(),
			"sentToday", sentToday.get(),
			"emailPathRemains", true);
	}

	@Transactional
	public Map<String, String> requestOtp(UUID userId, String phoneE164) {
		if (!props.isSmsEnabled()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"SMS OTP is off — use email / Google / Telegram");
		}
		if (props.getSmsBudgetCapPerDay() > 0 && sentToday.get() >= props.getSmsBudgetCapPerDay()) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "SMS daily budget cap reached");
		}
		if (phoneE164 == null || !phoneE164.startsWith("+")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phoneE164 like +91… required");
		}
		String code = String.format("%06d", (int) (Math.random() * 1_000_000));
		codes.put(userId.toString(), code);
		sentToday.incrementAndGet();
		// Real Msg91/Firebase would go here when funded; log + email mirror for safety
		log.info("DEV SMS OTP stub to {} code {}", phoneE164, code);
		users.findById(userId).ifPresent(u -> mailer.sendNotice(u.getEmail(), "SMS OTP mirror",
			"SMS is stubbed. Code: " + code + " (email path always available)"));
		return Map.of("status", "sent", "channel", "SMS_STUB_PLUS_EMAIL_MIRROR");
	}

	@Transactional
	public Map<String, Object> verifyOtp(UUID userId, String code) {
		if (!props.isSmsEnabled()) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "SMS OTP is off");
		}
		String expected = codes.get(userId.toString());
		if (expected == null || !expected.equals(code)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid SMS OTP");
		}
		codes.remove(userId.toString());
		UserAccount u = users.findById(userId).orElseThrow();
		u.setPhoneVerified(true);
		users.save(u);
		return Map.of("phoneVerified", true);
	}
}

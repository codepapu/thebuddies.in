package in.thebuddies.api.identity;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;

/**
 * Email OTP + Google + Telegram login; 24h unverified TTL.
 *
 * @author code.papu
 */
@Service
public class AuthService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final OtpStore otpStore;
	private final OtpMailer otpMailer;
	private final OtpRateLimiter otpRateLimiter;
	private final CaptchaGate captchaGate;
	private final UserAccountRepository users;
	private final TokenService tokens;
	private final AuthSessionService sessions;
	private final Duration otpTtl;
	private final Duration unverifiedTtl;
	private final String bootstrapAdminEmail;

	public AuthService(
		OtpStore otpStore,
		OtpMailer otpMailer,
		OtpRateLimiter otpRateLimiter,
		CaptchaGate captchaGate,
		UserAccountRepository users,
		TokenService tokens,
		AuthSessionService sessions,
		@Value("${app.auth.otp-ttl-minutes:10}") long otpTtlMinutes,
		@Value("${app.profile.unverified-ttl-hours:24}") long unverifiedTtlHours,
		@Value("${app.auth.bootstrap-admin-email:}") String bootstrapAdminEmail) {
		this.otpStore = otpStore;
		this.otpMailer = otpMailer;
		this.otpRateLimiter = otpRateLimiter;
		this.captchaGate = captchaGate;
		this.users = users;
		this.tokens = tokens;
		this.sessions = sessions;
		this.otpTtl = Duration.ofMinutes(otpTtlMinutes);
		this.unverifiedTtl = Duration.ofHours(unverifiedTtlHours);
		this.bootstrapAdminEmail = bootstrapAdminEmail == null ? "" : bootstrapAdminEmail.trim().toLowerCase(Locale.ROOT);
	}

	public Map<String, String> requestEmailOtp(String email) {
		String normalized = normalize(email);
		otpRateLimiter.checkAndRecord(normalized);
		String code = String.format("%06d", RANDOM.nextInt(1_000_000));
		otpStore.save(normalized, code, otpTtl);
		otpMailer.sendOtp(normalized, code);
		return Map.of(
			"message", "OTP sent via email",
			"email", normalized,
			"channel", "email",
			"expiresInMinutes", String.valueOf(otpTtl.toMinutes()));
	}

	@Transactional
	public Map<String, Object> verifyEmailOtp(String email, String code, String captchaStub, String userAgent) {
		String normalized = normalize(email);
		captchaGate.assertAllowed(normalized, captchaStub);
		String expected = otpStore.find(normalized)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "OTP expired or not found"));
		if (!expected.equals(code.trim())) {
			captchaGate.recordFailure(normalized);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid OTP");
		}
		otpStore.delete(normalized);
		captchaGate.clear(normalized);
		UserAccount account = users.findByEmailIgnoreCase(normalized).orElseGet(() -> createEmailUser(normalized));
		if (account.getStatus() == ProfileStatus.DELETED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account deleted");
		}
		account.setBadgeEmail(true);
		promoteAdminIfBootstrap(account);
		account = users.save(account);
		return issueAuth(account, userAgent);
	}

	@Transactional
	public UserAccount upsertGoogleUser(String email, String googleSub, String displayName) {
		UserAccount account = users.findByEmailIgnoreCase(normalize(email)).orElseGet(() -> {
			UserAccount created = new UserAccount();
			created.setEmail(normalize(email));
			created.setDisplayName(displayName);
			created.setAuthProvider(AuthProvider.GOOGLE);
			created.setGoogleSub(googleSub);
			created.setStatus(ProfileStatus.DRAFT);
			created.setCreatedAt(Instant.now());
			created.setDeleteAfter(Instant.now().plus(unverifiedTtl));
			created.setBadgeGoogle(true);
			created.setBadgeEmail(true);
			return users.save(created);
		});
		if (account.getGoogleSub() == null) {
			account.setGoogleSub(googleSub);
			account.setAuthProvider(AuthProvider.GOOGLE);
		}
		account.setBadgeGoogle(true);
		promoteAdminIfBootstrap(account);
		return users.save(account);
	}

	@Transactional
	public Map<String, Object> loginTelegram(String telegramId, String username, String userAgent) {
		UserAccount account = users.findByTelegramId(telegramId).orElseGet(() -> {
			String syntheticEmail = "tg-" + telegramId + "@telegram.local";
			UserAccount created = new UserAccount();
			created.setEmail(syntheticEmail);
			created.setTelegramId(telegramId);
			created.setDisplayName(username == null || username.isBlank() ? "Telegram user" : username);
			created.setAuthProvider(AuthProvider.TELEGRAM);
			created.setStatus(ProfileStatus.DRAFT);
			created.setCreatedAt(Instant.now());
			created.setDeleteAfter(Instant.now().plus(unverifiedTtl));
			return users.save(created);
		});
		if (account.getStatus() == ProfileStatus.DELETED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account deleted");
		}
		promoteAdminIfBootstrap(account);
		account = users.save(account);
		return issueAuth(account, userAgent);
	}

	public Map<String, Object> issueAuth(UserAccount account, String userAgent) {
		String token = tokens.issue(account);
		String jti = tokens.lastIssuedJti();
		sessions.record(account.getId(), jti, userAgent);
		return authPayload(account, token);
	}

	private UserAccount createEmailUser(String email) {
		UserAccount created = new UserAccount();
		created.setEmail(email);
		created.setAuthProvider(AuthProvider.EMAIL);
		created.setStatus(ProfileStatus.DRAFT);
		created.setCreatedAt(Instant.now());
		created.setDeleteAfter(Instant.now().plus(unverifiedTtl));
		created.setRole(UserRole.USER);
		created.setBadgeEmail(true);
		promoteAdminIfBootstrap(created);
		return users.save(created);
	}

	private void promoteAdminIfBootstrap(UserAccount account) {
		if (!bootstrapAdminEmail.isBlank() && bootstrapAdminEmail.equals(account.getEmail())) {
			account.setRole(UserRole.ADMIN);
		}
	}

	public Map<String, Object> authPayload(UserAccount account, String token) {
		return Map.of(
			"accessToken", token,
			"tokenType", "Bearer",
			"user", Map.of(
				"id", account.getId().toString(),
				"email", account.getEmail(),
				"displayName", account.getDisplayName() == null ? "" : account.getDisplayName(),
				"role", account.getRole().name(),
				"status", account.getStatus().name(),
				"deleteAfter", account.getDeleteAfter() == null ? "" : account.getDeleteAfter().toString()));
	}

	private static String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}

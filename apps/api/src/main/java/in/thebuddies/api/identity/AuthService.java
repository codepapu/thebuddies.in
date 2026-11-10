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
 * Email OTP login + account bootstrap with 24h unverified TTL.
 *
 * @author code.papu
 */
@Service
public class AuthService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final OtpStore otpStore;
	private final OtpMailer otpMailer;
	private final UserAccountRepository users;
	private final TokenService tokens;
	private final Duration otpTtl;
	private final Duration unverifiedTtl;
	private final String bootstrapAdminEmail;

	public AuthService(
		OtpStore otpStore,
		OtpMailer otpMailer,
		UserAccountRepository users,
		TokenService tokens,
		@Value("${app.auth.otp-ttl-minutes:10}") long otpTtlMinutes,
		@Value("${app.profile.unverified-ttl-hours:24}") long unverifiedTtlHours,
		@Value("${app.auth.bootstrap-admin-email:}") String bootstrapAdminEmail) {
		this.otpStore = otpStore;
		this.otpMailer = otpMailer;
		this.users = users;
		this.tokens = tokens;
		this.otpTtl = Duration.ofMinutes(otpTtlMinutes);
		this.unverifiedTtl = Duration.ofHours(unverifiedTtlHours);
		this.bootstrapAdminEmail = bootstrapAdminEmail == null ? "" : bootstrapAdminEmail.trim().toLowerCase(Locale.ROOT);
	}

	public Map<String, String> requestEmailOtp(String email) {
		String normalized = normalize(email);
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
	public Map<String, Object> verifyEmailOtp(String email, String code) {
		String normalized = normalize(email);
		String expected = otpStore.find(normalized)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "OTP expired or not found"));
		if (!expected.equals(code.trim())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid OTP");
		}
		otpStore.delete(normalized);
		UserAccount account = users.findByEmailIgnoreCase(normalized).orElseGet(() -> createEmailUser(normalized));
		if (account.getStatus() == ProfileStatus.DELETED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account deleted");
		}
		promoteAdminIfBootstrap(account);
		account = users.save(account);
		String token = tokens.issue(account);
		return authPayload(account, token);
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
			return users.save(created);
		});
		if (account.getGoogleSub() == null) {
			account.setGoogleSub(googleSub);
			account.setAuthProvider(AuthProvider.GOOGLE);
		}
		promoteAdminIfBootstrap(account);
		return users.save(account);
	}

	private UserAccount createEmailUser(String email) {
		UserAccount created = new UserAccount();
		created.setEmail(email);
		created.setAuthProvider(AuthProvider.EMAIL);
		created.setStatus(ProfileStatus.DRAFT);
		created.setCreatedAt(Instant.now());
		created.setDeleteAfter(Instant.now().plus(unverifiedTtl));
		created.setRole(UserRole.USER);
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

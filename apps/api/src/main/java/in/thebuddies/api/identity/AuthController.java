package in.thebuddies.api.identity;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

/**
 * Auth: email OTP + Telegram (+ Google via /oauth2/authorization/google).
 * No SMS / call OTP.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/auth")
@Validated
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final TelegramAuthService telegramAuth;
	private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;

	@Value("${app.auth.google.enabled:false}")
	private final boolean googleEnabled;

	@Value("${app.auth.telegram.bot-username:}")
	private final String telegramBotUsername;

	public record EmailOtpRequest(@NotBlank @Email String email) {
	}

	public record EmailOtpVerifyRequest(
		@NotBlank @Email String email,
		@NotBlank String code,
		String captchaStub) {
	}

	public record TelegramLoginRequest(
		@NotBlank String id,
		String firstName,
		String lastName,
		String username,
		String photoUrl,
		String authDate,
		@NotBlank String hash) {
	}

	@GetMapping("/providers")
	public Map<String, Object> providers() {
		boolean googleReady = googleEnabled && clientRegistrations.getIfAvailable() != null;
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("emailOtp", true);
		body.put("google", googleReady);
		body.put("telegram", telegramAuth.isEnabled());
		body.put("telegramBotUsername", telegramBotUsername);
		body.put("googleAuthUrl", googleReady ? "/oauth2/authorization/google" : "");
		body.put("sms", false);
		return body;
	}

	@PostMapping("/email/request-otp")
	public ResponseEntity<Map<String, String>> requestOtp(@RequestBody @Validated EmailOtpRequest body) {
		return ResponseEntity.accepted().body(authService.requestEmailOtp(body.email()));
	}

	@PostMapping("/email/verify-otp")
	public ResponseEntity<Map<String, Object>> verifyOtp(
		@RequestBody @Validated EmailOtpVerifyRequest body,
		@RequestHeader(value = "User-Agent", required = false) String userAgent) {
		return ResponseEntity.ok(authService.verifyEmailOtp(body.email(), body.code(), body.captchaStub(), userAgent));
	}

	@PostMapping("/telegram")
	public ResponseEntity<Map<String, Object>> telegram(
		@RequestBody @Validated TelegramLoginRequest body,
		@RequestHeader(value = "User-Agent", required = false) String userAgent) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("id", body.id());
		if (body.firstName() != null) {
			fields.put("first_name", body.firstName());
		}
		if (body.lastName() != null) {
			fields.put("last_name", body.lastName());
		}
		if (body.username() != null) {
			fields.put("username", body.username());
		}
		if (body.photoUrl() != null) {
			fields.put("photo_url", body.photoUrl());
		}
		if (body.authDate() != null) {
			fields.put("auth_date", body.authDate());
		}
		fields.put("hash", body.hash());
		telegramAuth.verify(fields);
		String display = body.username() != null && !body.username().isBlank()
			? body.username()
			: (body.firstName() == null ? "Telegram user" : body.firstName());
		return ResponseEntity.ok(authService.loginTelegram(body.id(), display, userAgent));
	}
}

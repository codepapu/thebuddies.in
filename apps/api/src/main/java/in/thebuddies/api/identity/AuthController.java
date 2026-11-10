package in.thebuddies.api.identity;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Auth: email OTP (+ Google OAuth via /oauth2/authorization/google when configured).
 * No SMS / call OTP.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/auth")
@Validated
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	public record EmailOtpRequest(@NotBlank @Email String email) {
	}

	public record EmailOtpVerifyRequest(
		@NotBlank @Email String email,
		@NotBlank String code) {
	}

	@PostMapping("/email/request-otp")
	public ResponseEntity<Map<String, String>> requestOtp(@RequestBody @Validated EmailOtpRequest body) {
		return ResponseEntity.accepted().body(authService.requestEmailOtp(body.email()));
	}

	@PostMapping("/email/verify-otp")
	public ResponseEntity<Map<String, Object>> verifyOtp(@RequestBody @Validated EmailOtpVerifyRequest body) {
		return ResponseEntity.ok(authService.verifyEmailOtp(body.email(), body.code()));
	}
}

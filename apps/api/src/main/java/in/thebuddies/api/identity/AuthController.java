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
 * Auth stubs — email OTP + OAuth wiring lands next.
 * v1 auth: email OTP + Google + Telegram only (no SMS).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/auth")
@Validated
public class AuthController {

	public record EmailOtpRequest(
		@NotBlank @Email String email) {
	}

	public record EmailOtpVerifyRequest(
		@NotBlank @Email String email,
		@NotBlank String code) {
	}

	@PostMapping("/email/request-otp")
	public ResponseEntity<Map<String, String>> requestOtp(@RequestBody @Validated EmailOtpRequest body) {
		// Stub: real OTP → Redis + Mailpit in next slice
		return ResponseEntity.accepted().body(Map.of(
			"message", "OTP will be emailed when mailer is wired",
			"email", body.email(),
			"channel", "email"));
	}

	@PostMapping("/email/verify-otp")
	public ResponseEntity<Map<String, String>> verifyOtp(@RequestBody @Validated EmailOtpVerifyRequest body) {
		return ResponseEntity.ok(Map.of(
			"message", "OTP verify stub — not authenticated yet",
			"email", body.email()));
	}
}

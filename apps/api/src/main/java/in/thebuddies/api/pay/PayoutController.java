package in.thebuddies.api.pay;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * Companion payout KYC + statement / tax CSV.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/payouts")
@Validated
@RequiredArgsConstructor
public class PayoutController {

	private final PayoutKycService payouts;
	private final TokenService tokens;

	public record KycBody(
		@NotBlank @Size(min = 10, max = 10) String pan,
		@NotBlank @Size(max = 120) String upi,
		@Size(max = 16) String ifsc,
		@Size(max = 16) String schedule) {
	}

	@GetMapping("/me")
	public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
		return payouts.me(tokens.requireUserId(jwt));
	}

	@PostMapping("/me/kyc")
	public Map<String, Object> kyc(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated KycBody body) {
		return payouts.submitKyc(
			tokens.requireUserId(jwt),
			body.pan(),
			body.upi(),
			body.ifsc(),
			body.schedule());
	}

	@PostMapping("/me/request")
	public Map<String, Object> request(@AuthenticationPrincipal Jwt jwt) {
		return payouts.requestPayout(tokens.requireUserId(jwt));
	}

	@GetMapping("/me/statement")
	public List<Map<String, Object>> statement(@AuthenticationPrincipal Jwt jwt) {
		return payouts.statement(tokens.requireUserId(jwt));
	}

	@GetMapping(value = "/me/tax.csv", produces = "text/csv")
	public String taxCsv(@AuthenticationPrincipal Jwt jwt) {
		return payouts.taxCsv(tokens.requireUserId(jwt));
	}
}

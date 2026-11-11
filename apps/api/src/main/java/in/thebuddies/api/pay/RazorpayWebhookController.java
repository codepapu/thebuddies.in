package in.thebuddies.api.pay;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/**
 * Razorpay webhooks — signature verified when live; permitAll in SecurityConfig.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/public/payments")
@RequiredArgsConstructor
public class RazorpayWebhookController {

	private final PaymentService payments;

	@PostMapping(value = "/razorpay/webhook", consumes = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, String> webhook(
		@RequestBody byte[] rawBody,
		@RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {
		return payments.handleWebhook(rawBody, signature);
	}
}

package in.thebuddies.api.pay;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

/**
 * HMAC-SHA256 helpers for Razorpay payment + webhook signatures.
 *
 * @author code.papu
 */
@Component
public class RazorpaySignature {

	public String hmacHex(String secret, String payload) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception e) {
			throw new IllegalStateException("HMAC failed", e);
		}
	}

	public boolean matches(String secret, String payload, String provided) {
		if (secret == null || secret.isBlank() || provided == null || provided.isBlank()) {
			return false;
		}
		String expected = hmacHex(secret, payload);
		return MessageDigest.isEqual(
			expected.getBytes(StandardCharsets.UTF_8),
			provided.getBytes(StandardCharsets.UTF_8));
	}

	public boolean verifyPayment(String keySecret, String orderId, String paymentId, String signature) {
		return matches(keySecret, orderId + "|" + paymentId, signature);
	}
}

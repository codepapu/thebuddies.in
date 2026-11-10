package in.thebuddies.api.identity;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Verifies Telegram Login Widget payload (HMAC-SHA256).
 *
 * @author code.papu
 */
@Service
public class TelegramAuthService {

	private final String botToken;
	private final boolean enabled;

	public TelegramAuthService(
		@Value("${app.auth.telegram.bot-token:}") String botToken,
		@Value("${app.auth.telegram.enabled:false}") boolean enabled) {
		this.botToken = botToken == null ? "" : botToken.trim();
		this.enabled = enabled && !this.botToken.isBlank();
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void verify(Map<String, String> fields) {
		if (!enabled) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Telegram login not configured");
		}
		String hash = fields.get("hash");
		if (hash == null || hash.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing Telegram hash");
		}
		String dataCheck = fields.entrySet().stream()
			.filter(e -> !"hash".equals(e.getKey()))
			.filter(e -> e.getValue() != null && !e.getValue().isBlank())
			.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, TreeMap::new))
			.entrySet().stream()
			.map(e -> e.getKey() + "=" + e.getValue())
			.collect(Collectors.joining("\n"));
		try {
			MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
			byte[] secretKey = sha256.digest(botToken.getBytes(StandardCharsets.UTF_8));
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
			byte[] digest = mac.doFinal(dataCheck.getBytes(StandardCharsets.UTF_8));
			String computed = toHex(digest);
			if (!computed.equalsIgnoreCase(hash)) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Telegram signature");
			}
		} catch (ResponseStatusException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Telegram verification failed");
		}
	}

	private static String toHex(byte[] bytes) {
		StringBuilder sb = new StringBuilder(bytes.length * 2);
		for (byte b : bytes) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}
}

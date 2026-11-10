package in.thebuddies.api.identity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * After N failed OTP verifies, require stub captcha token {@code pass}.
 *
 * @author code.papu
 */
@Component
public class CaptchaGate {

	private static final int FAIL_THRESHOLD = 3;
	private final Map<String, AtomicInteger> fails = new ConcurrentHashMap<>();

	public void assertAllowed(String emailNormalized, String captchaStub) {
		AtomicInteger n = fails.get(emailNormalized);
		if (n != null && n.get() >= FAIL_THRESHOLD) {
			if (captchaStub == null || !"pass".equalsIgnoreCase(captchaStub.trim())) {
				throw new ResponseStatusException(
					HttpStatus.TOO_MANY_REQUESTS,
					"Captcha required — send captchaStub=pass after failed attempts");
			}
		}
	}

	public void recordFailure(String emailNormalized) {
		fails.computeIfAbsent(emailNormalized, k -> new AtomicInteger()).incrementAndGet();
	}

	public void clear(String emailNormalized) {
		fails.remove(emailNormalized);
	}
}

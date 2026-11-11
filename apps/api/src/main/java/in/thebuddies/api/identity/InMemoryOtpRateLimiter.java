package in.thebuddies.api.identity;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Local OTP rate limit (high ceiling for AuthZ suites; Redis limiter for docker/prod).
 *
 * @author code.papu
 */
@Component
@Profile("local")
public class InMemoryOtpRateLimiter implements OtpRateLimiter {

	private static final int MAX_PER_HOUR = 200;
	private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

	@Override
	public void checkAndRecord(String emailNormalized) {
		Instant now = Instant.now();
		Instant windowStart = now.minusSeconds(3600);
		Deque<Instant> q = hits.computeIfAbsent(emailNormalized, k -> new ArrayDeque<>());
		synchronized (q) {
			while (!q.isEmpty() && q.peekFirst().isBefore(windowStart)) {
				q.removeFirst();
			}
			if (q.size() >= MAX_PER_HOUR) {
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many OTP requests — try later");
			}
			q.addLast(now);
		}
	}
}

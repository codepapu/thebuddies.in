package in.thebuddies.api.identity;

import java.time.Duration;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Redis OTP rate limit for docker profile.
 *
 * @author code.papu
 */
@Component
@Profile("docker")
public class RedisOtpRateLimiter implements OtpRateLimiter {

	private static final int MAX_PER_HOUR = 5;
	private final StringRedisTemplate redis;

	public RedisOtpRateLimiter(StringRedisTemplate redis) {
		this.redis = redis;
	}

	@Override
	public void checkAndRecord(String emailNormalized) {
		String key = "otp:rl:" + emailNormalized;
		Long count = redis.opsForValue().increment(key);
		if (count != null && count == 1L) {
			redis.expire(key, Duration.ofHours(1));
		}
		if (count != null && count > MAX_PER_HOUR) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many OTP requests — try later");
		}
	}
}

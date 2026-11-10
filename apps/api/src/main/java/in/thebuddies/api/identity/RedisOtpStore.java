package in.thebuddies.api.identity;

import java.time.Duration;
import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author code.papu
 */
@Component
@Profile("docker")
public class RedisOtpStore implements OtpStore {

	private static final String KEY_PREFIX = "otp:email:";

	private final StringRedisTemplate redis;

	public RedisOtpStore(StringRedisTemplate redis) {
		this.redis = redis;
	}

	@Override
	public void save(String email, String code, Duration ttl) {
		redis.opsForValue().set(KEY_PREFIX + normalize(email), code, ttl);
	}

	@Override
	public Optional<String> find(String email) {
		return Optional.ofNullable(redis.opsForValue().get(KEY_PREFIX + normalize(email)));
	}

	@Override
	public void delete(String email) {
		redis.delete(KEY_PREFIX + normalize(email));
	}

	private static String normalize(String email) {
		return email.trim().toLowerCase();
	}
}

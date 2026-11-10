package in.thebuddies.api.identity;

import java.time.Duration;
import java.util.Optional;

/**
 * Stores email OTP codes (Redis in docker, in-memory for local).
 *
 * @author code.papu
 */
public interface OtpStore {

	void save(String email, String code, Duration ttl);

	Optional<String> find(String email);

	void delete(String email);
}

package in.thebuddies.api.identity;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * @author code.papu
 */
@Component
@Profile("local")
public class InMemoryOtpStore implements OtpStore {

	private record Entry(String code, Instant expiresAt) {
	}

	private final Map<String, Entry> store = new ConcurrentHashMap<>();

	@Override
	public void save(String email, String code, Duration ttl) {
		store.put(normalize(email), new Entry(code, Instant.now().plus(ttl)));
	}

	@Override
	public Optional<String> find(String email) {
		Entry entry = store.get(normalize(email));
		if (entry == null) {
			return Optional.empty();
		}
		if (Instant.now().isAfter(entry.expiresAt())) {
			store.remove(normalize(email));
			return Optional.empty();
		}
		return Optional.of(entry.code());
	}

	@Override
	public void delete(String email) {
		store.remove(normalize(email));
	}

	private static String normalize(String email) {
		return email.trim().toLowerCase();
	}
}

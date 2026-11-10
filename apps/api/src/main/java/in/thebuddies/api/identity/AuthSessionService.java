package in.thebuddies.api.identity;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Active session list + revoke all.
 *
 * @author code.papu
 */
@Service
public class AuthSessionService {

	private final AuthSessionRepository sessions;

	public AuthSessionService(AuthSessionRepository sessions) {
		this.sessions = sessions;
	}

	@Transactional
	public void record(UUID userId, String jti, String userAgent) {
		if (jti == null || jti.isBlank()) {
			return;
		}
		AuthSession session = new AuthSession();
		session.setUserId(userId);
		session.setTokenJti(jti);
		session.setUserAgent(userAgent == null ? "" : userAgent.substring(0, Math.min(userAgent.length(), 512)));
		session.setCreatedAt(Instant.now());
		sessions.save(session);
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> listActive(UUID userId) {
		return sessions.findByUserIdAndRevokedAtIsNull(userId).stream()
			.map(s -> Map.<String, Object>of(
				"id", s.getId().toString(),
				"createdAt", s.getCreatedAt().toString(),
				"userAgent", s.getUserAgent() == null ? "" : s.getUserAgent()))
			.toList();
	}

	@Transactional
	public void revokeAll(UUID userId) {
		Instant now = Instant.now();
		List<AuthSession> active = sessions.findByUserIdAndRevokedAtIsNull(userId);
		for (AuthSession s : active) {
			s.setRevokedAt(now);
		}
		sessions.saveAll(active);
	}

	@Transactional(readOnly = true)
	public void assertNotRevoked(String jti) {
		if (jti == null || jti.isBlank()) {
			return;
		}
		sessions.findByTokenJti(jti).ifPresent(s -> {
			if (s.getRevokedAt() != null) {
				throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session revoked");
			}
		});
	}
}

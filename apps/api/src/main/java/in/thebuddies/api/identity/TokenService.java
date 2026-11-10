package in.thebuddies.api.identity;

import java.time.Instant;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.util.Base64;

import in.thebuddies.api.profile.UserAccount;

/**
 * Issues HS256 JWTs after email/Google/Telegram auth.
 *
 * @author code.papu
 */
@Service
public class TokenService {

	private final JwtEncoder encoder;
	private final long ttlSeconds;
	private final ThreadLocal<String> lastJti = new ThreadLocal<>();

	public TokenService(
		@Value("${app.auth.jwt-secret:thebuddies-dev-secret-change-me-32b}") String secret,
		@Value("${app.auth.jwt-ttl-seconds:86400}") long ttlSeconds) {
		byte[] keyBytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
		if (keyBytes.length < 32) {
			keyBytes = Base64.encode(keyBytes).toString().repeat(2).getBytes(java.nio.charset.StandardCharsets.UTF_8);
		}
		SecretKey key = new javax.crypto.spec.SecretKeySpec(keyBytes, 0, 32, "HmacSHA256");
		this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
		this.ttlSeconds = ttlSeconds;
	}

	public String issue(UserAccount account) {
		Instant now = Instant.now();
		String jti = UUID.randomUUID().toString();
		lastJti.set(jti);
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.issuer("thebuddies.in")
			.issuedAt(now)
			.expiresAt(now.plusSeconds(ttlSeconds))
			.subject(account.getId().toString())
			.id(jti)
			.claim("email", account.getEmail())
			.claim("role", account.getRole().name())
			.claim("status", account.getStatus().name())
			.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public String lastIssuedJti() {
		return lastJti.get();
	}

	public UUID requireUserId(org.springframework.security.oauth2.jwt.Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}

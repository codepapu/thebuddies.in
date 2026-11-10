package in.thebuddies.api.config;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import com.nimbusds.jose.util.Base64;

/**
 * Symmetric JWT decoder for API Bearer tokens.
 *
 * @author code.papu
 */
@Configuration
public class JwtConfig {

	@Bean
	JwtDecoder jwtDecoder(
		@Value("${app.auth.jwt-secret:thebuddies-dev-secret-change-me-32b}") String secret) {
		byte[] keyBytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
		if (keyBytes.length < 32) {
			keyBytes = Base64.encode(keyBytes).toString().repeat(2).getBytes(java.nio.charset.StandardCharsets.UTF_8);
		}
		SecretKey key = new SecretKeySpec(keyBytes, 0, 32, "HmacSHA256");
		return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
	}
}

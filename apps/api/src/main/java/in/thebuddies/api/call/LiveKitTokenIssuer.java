package in.thebuddies.api.call;

import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import lombok.RequiredArgsConstructor;

/**
 * Issues LiveKit access tokens (HS256) — no Agora/Twilio.
 *
 * @author code.papu
 */
@Component
@RequiredArgsConstructor
public class LiveKitTokenIssuer {

	@Value("${app.livekit.url:ws://localhost:7880}")
	private final String url;

	@Value("${app.livekit.api-key:devkey}")
	private final String apiKey;

	@Value("${app.livekit.api-secret:secret}")
	private final String apiSecret;

	@Value("${app.livekit.token-ttl-seconds:3600}")
	private final long ttlSeconds;

	public String url() {
		return url;
	}

	public String issue(String roomName, UUID identity, String displayName, boolean canPublishVideo) {
		Instant now = Instant.now();
		Map<String, Object> video = new LinkedHashMap<>();
		video.put("roomJoin", true);
		video.put("room", roomName);
		video.put("canPublish", true);
		video.put("canSubscribe", true);
		video.put("canPublishData", true);
		if (!canPublishVideo) {
			video.put("canPublishSources", new String[] {"microphone", "screen_share", "screen_share_audio"});
		}
		String name = displayName == null || displayName.isBlank() ? identity.toString() : displayName;
		return JWT.create()
			.withIssuer(apiKey)
			.withSubject(identity.toString())
			.withJWTId(UUID.randomUUID().toString())
			.withIssuedAt(Date.from(now))
			.withNotBefore(Date.from(now.minusSeconds(10)))
			.withExpiresAt(Date.from(now.plusSeconds(ttlSeconds)))
			.withClaim("name", name)
			.withClaim("video", video)
			.sign(Algorithm.HMAC256(apiSecret));
	}
}

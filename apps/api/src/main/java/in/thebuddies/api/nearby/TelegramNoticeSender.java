package in.thebuddies.api.nearby;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * Optional Telegram Bot API notices (never SMS).
 *
 * @author code.papu
 */
@Slf4j
@Component
public class TelegramNoticeSender {

	private final String botToken;
	private final boolean enabled;
	private final HttpClient http = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(5))
		.build();

	public TelegramNoticeSender(
		@Value("${app.auth.telegram.bot-token:}") String botToken,
		@Value("${app.auth.telegram.enabled:false}") boolean enabled) {
		this.botToken = botToken == null ? "" : botToken.trim();
		this.enabled = enabled && !this.botToken.isBlank();
	}

	public void send(String telegramChatId, String text) {
		if (!enabled || telegramChatId == null || telegramChatId.isBlank()) {
			return;
		}
		try {
			String body = "chat_id=" + URLEncoder.encode(telegramChatId, StandardCharsets.UTF_8)
				+ "&text=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
			HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create("https://api.telegram.org/bot" + botToken + "/sendMessage"))
				.timeout(Duration.ofSeconds(8))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.build();
			HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
			if (res.statusCode() >= 300) {
				log.warn("Telegram notice failed status={} body={}", res.statusCode(), res.body());
			}
		} catch (Exception ex) {
			log.warn("Telegram notice failed: {}", ex.toString());
		}
	}
}

package in.thebuddies.api.chat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * REST chat history + send (STOMP broadcast side-channel).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/bookings/{bookingId}/messages")
@Validated
public class ChatController {

	private final ChatService chat;
	private final TokenService tokens;

	public ChatController(ChatService chat, TokenService tokens) {
		this.chat = chat;
		this.tokens = tokens;
	}

	public record SendBody(@NotBlank @Size(max = 2000) String body) {
	}

	@GetMapping
	public List<Map<String, Object>> history(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId) {
		return chat.history(tokens.requireUserId(jwt), bookingId);
	}

	@PostMapping
	public Map<String, Object> send(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId,
		@RequestBody @Validated SendBody body) {
		return chat.send(tokens.requireUserId(jwt), bookingId, body.body());
	}

	@PostMapping("/{messageId}/read")
	public Map<String, String> read(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId,
		@PathVariable UUID messageId) {
		chat.markRead(tokens.requireUserId(jwt), bookingId, messageId);
		return Map.of("status", "ok");
	}
}

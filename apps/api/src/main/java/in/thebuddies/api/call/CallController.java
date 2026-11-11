package in.thebuddies.api.call;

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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * LiveKit room tokens + call safety (P03).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/bookings/{bookingId}/call")
@Validated
public class CallController {

	private final CallService calls;
	private final TokenService tokens;

	public CallController(CallService calls, TokenService tokens) {
		this.calls = calls;
		this.tokens = tokens;
	}

	public record TokenBody(@NotNull CallMode mode) {
	}

	public record EventBody(
		@NotBlank String eventType,
		CallMode mode,
		@Size(max = 500) String detail) {
	}

	public record ReportEndBody(
		@NotBlank String reason,
		@Size(max = 1000) String details,
		CallMode mode) {
	}

	@PostMapping("/token")
	public Map<String, Object> token(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId,
		@RequestBody @Validated TokenBody body) {
		return calls.issueToken(tokens.requireUserId(jwt), bookingId, body.mode());
	}

	@PostMapping("/events")
	public Map<String, String> events(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId,
		@RequestBody @Validated EventBody body) {
		return calls.recordEvent(
			tokens.requireUserId(jwt),
			bookingId,
			body.eventType(),
			body.mode(),
			body.detail());
	}

	@PostMapping("/report-end")
	public Map<String, Object> reportEnd(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId,
		@RequestBody @Validated ReportEndBody body) {
		return calls.reportAndEnd(
			tokens.requireUserId(jwt),
			bookingId,
			body.reason(),
			body.details(),
			body.mode());
	}

	@GetMapping("/audit")
	public List<Map<String, Object>> audit(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId) {
		return calls.auditTrail(tokens.requireUserId(jwt), bookingId);
	}
}

package in.thebuddies.api.social;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.notify.NotificationService;
import in.thebuddies.api.profile.ProfileService;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Block, report, favorites, icebreakers.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1")
@Validated
public class SocialController {

	private final UserBlockRepository blocks;
	private final FavoriteRepository favorites;
	private final ModerationReportRepository reports;
	private final UserAccountRepository users;
	private final ProfileService profiles;
	private final TokenService tokens;
	private final NotificationService notifications;

	public SocialController(
		UserBlockRepository blocks,
		FavoriteRepository favorites,
		ModerationReportRepository reports,
		UserAccountRepository users,
		ProfileService profiles,
		TokenService tokens,
		NotificationService notifications) {
		this.blocks = blocks;
		this.favorites = favorites;
		this.reports = reports;
		this.users = users;
		this.profiles = profiles;
		this.tokens = tokens;
		this.notifications = notifications;
	}

	public record BlockBody(@NotNull UUID userId) {
	}

	public record ReportBody(
		UUID targetUserId,
		UUID bookingId,
		UUID messageId,
		@NotBlank String reason,
		@Size(max = 1000) String details) {
	}

	@PostMapping("/blocks")
	public Map<String, String> block(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated BlockBody body) {
		UUID me = tokens.requireUserId(jwt);
		if (me.equals(body.userId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot block yourself");
		}
		if (!blocks.existsByBlockerIdAndBlockedId(me, body.userId())) {
			UserBlock b = new UserBlock();
			b.setBlockerId(me);
			b.setBlockedId(body.userId());
			b.setCreatedAt(Instant.now());
			blocks.save(b);
		}
		return Map.of("status", "blocked");
	}

	@PostMapping("/reports")
	public Map<String, String> report(@AuthenticationPrincipal Jwt jwt, @RequestBody @Validated ReportBody body) {
		UUID me = tokens.requireUserId(jwt);
		ModerationReport r = new ModerationReport();
		r.setReporterId(me);
		r.setTargetUserId(body.targetUserId());
		r.setBookingId(body.bookingId());
		r.setMessageId(body.messageId());
		r.setReason(body.reason());
		r.setDetails(body.details());
		r.setCreatedAt(Instant.now());
		reports.save(r);
		return Map.of("status", "reported", "id", r.getId().toString());
	}

	@PostMapping("/favorites/{companionId}")
	public Map<String, String> favorite(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID companionId) {
		UUID me = tokens.requireUserId(jwt);
		if (!favorites.existsBySeekerIdAndCompanionId(me, companionId)) {
			Favorite f = new Favorite();
			f.setSeekerId(me);
			f.setCompanionId(companionId);
			f.setCreatedAt(Instant.now());
			favorites.save(f);
		}
		return Map.of("status", "saved");
	}

	@DeleteMapping("/favorites/{companionId}")
	public Map<String, String> unfavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID companionId) {
		UUID me = tokens.requireUserId(jwt);
		favorites.findBySeekerIdAndCompanionId(me, companionId).ifPresent(favorites::delete);
		return Map.of("status", "removed");
	}

	@GetMapping("/favorites")
	public List<Map<String, Object>> listFavorites(@AuthenticationPrincipal Jwt jwt) {
		UUID me = tokens.requireUserId(jwt);
		return favorites.findBySeekerIdOrderByCreatedAtDesc(me).stream()
			.map(f -> users.findById(f.getCompanionId())
				.filter(u -> u.getStatus() == ProfileStatus.VERIFIED)
				.map(profiles::toPublicCard)
				.orElse(Map.of("id", f.getCompanionId().toString())))
			.toList();
	}

	@GetMapping("/icebreakers")
	public List<String> icebreakers() {
		return List.of(
			"What's your favourite café near you?",
			"Gym morning or evening?",
			"One hobby you'd teach a buddy?",
			"Hindi or English for banter?");
	}

	@GetMapping("/notifications")
	public List<Map<String, Object>> notifications(@AuthenticationPrincipal Jwt jwt) {
		return notifications.list(tokens.requireUserId(jwt));
	}

	@PostMapping("/notifications/{id}/read")
	public Map<String, String> readNotif(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
		notifications.markRead(tokens.requireUserId(jwt), id);
		return Map.of("status", "ok");
	}

	@PostMapping("/me/presence")
	public Map<String, Object> presence(@AuthenticationPrincipal Jwt jwt) {
		UUID me = tokens.requireUserId(jwt);
		UserAccount account = users.findById(me)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		notifications.touchPresence(account);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("onlineNow", account.isOnlineNow());
		out.put("lastSeenAt", account.getLastSeenAt() == null ? "" : account.getLastSeenAt().toString());
		return out;
	}
}

package in.thebuddies.api.admin;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.profile.ProfileService;
import in.thebuddies.api.profile.UserAccount;

/**
 * Admin verify queue — AuthZ on API (not UI-only).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/admin/profiles")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProfileController {

	private final ProfileService profiles;

	public AdminProfileController(ProfileService profiles) {
		this.profiles = profiles;
	}

	@GetMapping("/pending")
	public List<Map<String, Object>> pending() {
		return profiles.listPendingReview().stream().map(profiles::toView).toList();
	}

	@PostMapping("/{id}/verify")
	public ResponseEntity<Map<String, Object>> verify(@PathVariable UUID id) {
		UserAccount account = profiles.verify(id);
		return ResponseEntity.ok(profiles.toView(account));
	}

	@PostMapping("/{id}/reject")
	public ResponseEntity<Map<String, Object>> reject(@PathVariable UUID id) {
		UserAccount account = profiles.reject(id);
		return ResponseEntity.ok(profiles.toView(account));
	}
}

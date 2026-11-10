package in.thebuddies.api.profile;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Profile submit-for-verify + admin decisions. Search/Nearby only VERIFIED (later).
 *
 * @author code.papu
 */
@Service
public class ProfileService {

	private final UserAccountRepository users;

	public ProfileService(UserAccountRepository users) {
		this.users = users;
	}

	public Map<String, Object> toView(UserAccount account) {
		return Map.of(
			"id", account.getId().toString(),
			"email", account.getEmail(),
			"displayName", account.getDisplayName() == null ? "" : account.getDisplayName(),
			"role", account.getRole().name(),
			"status", account.getStatus().name(),
			"authProvider", account.getAuthProvider().name(),
			"createdAt", account.getCreatedAt().toString(),
			"verifiedAt", account.getVerifiedAt() == null ? "" : account.getVerifiedAt().toString(),
			"deleteAfter", account.getDeleteAfter() == null ? "" : account.getDeleteAfter().toString());
	}

	@Transactional(readOnly = true)
	public UserAccount requireUser(UUID id) {
		return users.findById(id)
			.filter(u -> u.getStatus() != ProfileStatus.DELETED)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	@Transactional
	public UserAccount updateDisplayName(UUID id, String displayName) {
		UserAccount account = requireUser(id);
		account.setDisplayName(displayName == null ? null : displayName.trim());
		return users.save(account);
	}

	@Transactional
	public UserAccount submitForReview(UUID id) {
		UserAccount account = requireUser(id);
		if (account.getStatus() == ProfileStatus.VERIFIED) {
			return account;
		}
		if (account.getDisplayName() == null || account.getDisplayName().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "displayName required before submit");
		}
		account.setStatus(ProfileStatus.PENDING_REVIEW);
		return users.save(account);
	}

	@Transactional(readOnly = true)
	public List<UserAccount> listPendingReview() {
		return users.findAll().stream()
			.filter(u -> u.getStatus() == ProfileStatus.PENDING_REVIEW)
			.toList();
	}

	@Transactional
	public UserAccount verify(UUID id) {
		UserAccount account = requireUser(id);
		account.setStatus(ProfileStatus.VERIFIED);
		account.setVerifiedAt(Instant.now());
		account.setDeleteAfter(null);
		return users.save(account);
	}

	@Transactional
	public UserAccount reject(UUID id) {
		UserAccount account = requireUser(id);
		account.setStatus(ProfileStatus.REJECTED);
		return users.save(account);
	}
}

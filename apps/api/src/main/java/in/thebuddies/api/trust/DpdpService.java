package in.thebuddies.api.trust;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.AuthSessionRepository;
import in.thebuddies.api.profile.ProfileStatus;
import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * DPDP export + delete (anonymize PII; keep fraud signals).
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class DpdpService {

	private final UserAccountRepository users;
	private final AuthSessionRepository sessions;

	@Transactional(readOnly = true)
	public Map<String, Object> export(UUID userId) {
		UserAccount u = users.findById(userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("exportedAt", Instant.now().toString());
		m.put("purpose", "DPDP data download");
		m.put("id", u.getId().toString());
		m.put("email", u.getEmail());
		m.put("displayName", u.getDisplayName());
		m.put("city", u.getCity());
		m.put("status", u.getStatus().name());
		m.put("subscriptionTier", u.getSubscriptionTier());
		m.put("creditBalance", u.getCreditBalance());
		m.put("bookingsCompleted", u.getBookingsCompleted());
		m.put("consentAge", u.isConsentAge());
		m.put("consentMarketing", u.isConsentMarketing());
		m.put("consentVibe", u.isConsentVibe());
		m.put("retentionNote", "Unverified drafts auto-delete ≤24h; verified accounts retained until delete request");
		return m;
	}

	@Transactional
	public Map<String, String> deleteAccount(UUID userId) {
		UserAccount u = users.findById(userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		sessions.findByUserIdAndRevokedAtIsNull(userId).forEach(sessions::delete);
		String tomb = "deleted+" + userId + "@thebuddies.invalid";
		u.setEmail(tomb);
		u.setDisplayName("Deleted user");
		u.setBio(null);
		u.setGoogleSub(null);
		u.setTelegramId(null);
		u.setAvatarKey(null);
		u.setPhotoKeys(null);
		u.setIdDocumentKey(null);
		u.setLivenessSelfieKey(null);
		u.setCreditBalance(0);
		u.setStatus(ProfileStatus.REJECTED);
		u.setSuspended(true);
		u.setSuspendReason("Account deleted (DPDP)");
		u.setDeletedAt(Instant.now());
		u.setGhostMode(true);
		u.setCompanionEnabled(false);
		u.setSeekerEnabled(false);
		users.save(u);
		return Map.of("status", "deleted", "note", "PII wiped; anonymized fraud signals retained");
	}
}

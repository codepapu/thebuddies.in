package in.thebuddies.api.pay;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.profile.UserAccount;
import in.thebuddies.api.profile.UserAccountRepository;
import lombok.RequiredArgsConstructor;

/**
 * DigiLocker / strong KYC gate for first paid offline booking.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class KycGateService {

	private final UserAccountRepository users;
	private final PaymentProperties props;

	@Transactional(readOnly = true)
	public void assertPaidOfflineAllowed(UUID userId) {
		UserAccount u = users.findById(userId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		if (u.isStrongKycVerified()) {
			return;
		}
		if (props.isDigilockerEnabled()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
				"DigiLocker (or strong age KYC) required before first paid offline booking");
		}
		// Manual ID path remains: admin marks strongKycVerified; until DigiLocker funded, allow verified profiles
		if (u.getIdDocumentKey() == null || u.getIdDocumentKey().isBlank()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
				"Upload ID (manual path) before paid offline booking");
		}
	}

	@Transactional
	public Map<String, Object> markDigilockerStub(UUID userId, String ref) {
		UserAccount u = users.findById(userId).orElseThrow();
		u.setDigilockerRef(ref == null ? "stub" : ref.trim());
		u.setStrongKycVerified(true);
		users.save(u);
		return Map.of(
			"strongKycVerified", true,
			"digilockerRef", u.getDigilockerRef(),
			"note", props.isDigilockerEnabled() ? "Live DigiLocker path" : "Stub / manual strong KYC");
	}
}

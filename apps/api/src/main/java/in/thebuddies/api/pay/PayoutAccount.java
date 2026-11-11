package in.thebuddies.api.pay;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Companion payout KYC (PAN + UPI/bank). Never store full PAN.
 *
 * @author code.papu
 */
@Entity
@Table(name = "payout_accounts")
@Getter
@Setter
public class PayoutAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false, unique = true)
	private UUID userId;

	@Column(name = "pan_hash", length = 128)
	private String panHash;

	@Column(name = "pan_last4", length = 4)
	private String panLast4;

	@Column(name = "upi_vpa", length = 120)
	private String upiVpa;

	@Column(name = "bank_account_last4", length = 4)
	private String bankAccountLast4;

	@Column(length = 16)
	private String ifsc;

	@Column(name = "penny_drop_status", nullable = false, length = 32)
	private String pennyDropStatus = "NONE";

	@Column(nullable = false)
	private boolean verified;

	@Column(nullable = false, length = 16)
	private String schedule = "WEEKLY";

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();
}

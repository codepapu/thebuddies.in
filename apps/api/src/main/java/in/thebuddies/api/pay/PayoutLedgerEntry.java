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
 * Companion payout ledger (INR paise).
 *
 * @author code.papu
 */
@Entity
@Table(name = "payout_ledger")
@Getter
@Setter
public class PayoutLedgerEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "escrow_id")
	private UUID escrowId;

	@Column(name = "amount_paise", nullable = false)
	private int amountPaise;

	@Column(name = "entry_type", nullable = false, length = 32)
	private String entryType;

	@Column(length = 500)
	private String note;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

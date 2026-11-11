package in.thebuddies.api.billing;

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
 * Closed-loop coin ledger line (not withdrawable cash).
 *
 * @author code.papu
 */
@Entity
@Table(name = "coin_ledger")
@Getter
@Setter
public class CoinLedgerEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	@Column(name = "entry_type", nullable = false, length = 32)
	private String entryType;

	@Column(nullable = false)
	private int amount;

	@Column(name = "balance_after", nullable = false)
	private int balanceAfter;

	@Column(nullable = false, length = 250)
	private String reason;

	@Column(name = "booking_id")
	private UUID bookingId;

	@Column(name = "expires_at")
	private Instant expiresAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}

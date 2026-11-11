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
 * Escrow after booking pay — release on dual checkout or 72h.
 *
 * @author code.papu
 */
@Entity
@Table(name = "escrow_holds")
@Getter
@Setter
public class EscrowHold {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "booking_id", nullable = false, unique = true)
	private UUID bookingId;

	@Column(name = "payment_intent_id", nullable = false)
	private UUID paymentIntentId;

	@Column(name = "amount_paise", nullable = false)
	private int amountPaise;

	@Column(name = "commission_paise", nullable = false)
	private int commissionPaise;

	@Column(name = "companion_paise", nullable = false)
	private int companionPaise;

	@Column(nullable = false, length = 32)
	private String status;

	@Column(name = "frozen_by_dispute", nullable = false)
	private boolean frozenByDispute;

	@Column(name = "release_after")
	private Instant releaseAfter;

	@Column(name = "released_at")
	private Instant releasedAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();
}

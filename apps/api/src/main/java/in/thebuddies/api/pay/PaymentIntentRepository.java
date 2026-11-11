package in.thebuddies.api.pay;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface PaymentIntentRepository extends JpaRepository<PaymentIntent, UUID> {

	Optional<PaymentIntent> findByIdempotencyKey(String idempotencyKey);

	Optional<PaymentIntent> findByRazorpayOrderId(String razorpayOrderId);

	List<PaymentIntent> findTop100ByUserIdOrderByCreatedAtDesc(UUID userId);

	List<PaymentIntent> findByStatusAndPendingUntilBefore(String status, Instant cutoff);
}

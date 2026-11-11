package in.thebuddies.api.trust;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface PromoRedemptionRepository extends JpaRepository<PromoRedemption, UUID> {

	boolean existsByPromoIdAndUserId(UUID promoId, UUID userId);
}

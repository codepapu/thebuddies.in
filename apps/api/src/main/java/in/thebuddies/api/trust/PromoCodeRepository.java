package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface PromoCodeRepository extends JpaRepository<PromoCode, UUID> {

	Optional<PromoCode> findByCodeIgnoreCase(String code);
}

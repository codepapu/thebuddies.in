package in.thebuddies.api.catalog;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface PriceBandRepository extends JpaRepository<PriceBand, UUID> {

	List<PriceBand> findByCityIdOrderByBandAsc(UUID cityId);
}

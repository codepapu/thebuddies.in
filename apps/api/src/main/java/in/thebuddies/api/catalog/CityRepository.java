package in.thebuddies.api.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface CityRepository extends JpaRepository<City, UUID> {

	List<City> findByActiveTrueOrderByNameAsc();

	Optional<City> findByCodeIgnoreCase(String code);
}

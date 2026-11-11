package in.thebuddies.api.trust;

import java.util.UUID;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author code.papu
 */
public interface HelpArticleRepository extends JpaRepository<HelpArticle, UUID> {

	Optional<HelpArticle> findBySlugAndPublishedTrue(String slug);

	boolean existsBySlug(String slug);

	List<HelpArticle> findByPublishedTrueOrderByCategoryAscTitleAsc();
}

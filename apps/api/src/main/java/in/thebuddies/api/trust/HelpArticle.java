package in.thebuddies.api.trust;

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
 * Help Center CMS article.
 *
 * @author code.papu
 */
@Entity
@Table(name = "help_articles")
@Getter
@Setter
public class HelpArticle {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, unique = true, length = 120)
	private String slug;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, length = 8000)
	private String body;

	@Column(nullable = false, length = 64)
	private String category;

	@Column(nullable = false)
	private boolean published = true;
}

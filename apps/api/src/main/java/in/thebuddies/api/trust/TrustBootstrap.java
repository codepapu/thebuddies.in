package in.thebuddies.api.trust;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/**
 * Seeds feature flags + Help Center articles once.
 *
 * @author code.papu
 */
@Component
@RequiredArgsConstructor
public class TrustBootstrap implements ApplicationRunner {

	private final FeatureFlagRepository flags;
	private final HelpArticleRepository articles;

	@Override
	public void run(ApplicationArguments args) {
		ensureFlag("MAINTENANCE_MODE", null, false, "Global maintenance");
		ensureFlag("OFFLINE_MEETS", "BLR", true, "Offline meets kill switch");
		ensureFlag("VIDEO_CALLS", null, true, "Video kill switch");
		ensureFlag("NEARBY", null, true, "Nearby kill switch");
		ensureArticle("is-this-dating", "Is this dating?",
			"No. The Buddies is for gym partners, study buddies, café meetups, and other public hangouts. Platonic only — not romance-for-hire, not escorting.",
			"faq");
		ensureArticle("safety", "Safety basics",
			"Meet somewhere busy and public. Use check-in and SOS on offline sessions. Only share your live trip if both of you agree. If something feels off, report it.",
			"safety");
		ensureArticle("coins-cancel", "Coins & cancellations",
			"Coins stay inside the app — they aren’t cash you can withdraw. Cancel early when you can. If you’re ill or something outside your control hits, write to support. Opening a dispute freezes credits until it’s settled.",
			"booking");
		ensureArticle("grievance", "Grievance officer",
			"For a formal grievance (IT Rules), email grievance@thebuddies.in — we’ll publish the officer details when the company entity is live. Banned accounts get one appeal from Trust → Ban appeal.",
			"legal");
	}

	private void ensureFlag(String key, String city, boolean enabled, String note) {
		if (flags.findByFlagKey(key).isEmpty()) {
			FeatureFlag f = new FeatureFlag();
			f.setFlagKey(key);
			f.setCityCode(city);
			f.setEnabled(enabled);
			f.setNote(note);
			flags.save(f);
		}
	}

	private void ensureArticle(String slug, String title, String body, String category) {
		if (!articles.existsBySlug(slug)) {
			HelpArticle a = new HelpArticle();
			a.setSlug(slug);
			a.setTitle(title);
			a.setBody(body);
			a.setCategory(category);
			a.setPublished(true);
			articles.save(a);
		}
	}
}

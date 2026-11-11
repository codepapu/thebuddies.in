package in.thebuddies.api.trust;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * Soft keyword blacklist for solicitations + minor-detection freeze signal.
 *
 * @author code.papu
 */
@Component
public class ContentKeywordFilter {

	private static final Pattern SOLICIT = Pattern.compile(
		"(?i)\\b(escort|onlyfans|sex for|hookup for pay|pay for sex|nude pics for money|"
			+ "send nudes|nude video|naked on (call|cam|video)|cam ?sex|sex chat|"
			+ "show (me )?(your )?(boobs|breast|dick|penis)|porn|xxx session)\\b");
	private static final Pattern NSFW_CALL = Pattern.compile(
		"(?i)\\b(get naked|strip (on|for) (video|call|cam)|flash (me|on camera)|"
			+ "turn (the )?camera (to|on) (my |your )?(body|chest|below)|"
			+ "sexual (video|call)|intimate video call)\\b");
	private static final Pattern MINOR = Pattern.compile(
		"(?i)\\b(i'?m\\s*1[0-7]\\b|i am\\s*1[0-7]\\b|under\\s*18|still in school and 16|i'?m sixteen|i'?m seventeen)\\b");
	private static final Pattern REVIEW_TOXIC = Pattern.compile(
		"(?i)\\b(whore|slut|caste|brahmin|dalit|go die)\\b");

	public boolean isSolicitation(String text) {
		return text != null && SOLICIT.matcher(text).find();
	}

	/** Sexual / nude pressure on calls or chat — hard block. */
	public boolean isNsfwPressure(String text) {
		return text != null && (NSFW_CALL.matcher(text).find() || SOLICIT.matcher(text).find());
	}

	public boolean impliesMinor(String text) {
		return text != null && MINOR.matcher(text).find();
	}

	public boolean needsReviewModeration(String text) {
		return text != null && REVIEW_TOXIC.matcher(text).find();
	}

	public String scrubReview(String text) {
		if (text == null) {
			return null;
		}
		String t = text.trim();
		if (t.length() > 1000) {
			t = t.substring(0, 1000);
		}
		return t;
	}

	public static String normalize(String s) {
		return s == null ? "" : s.toLowerCase(Locale.ROOT);
	}
}

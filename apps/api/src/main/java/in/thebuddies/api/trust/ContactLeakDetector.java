package in.thebuddies.api.trust;

import java.util.regex.Pattern;

/**
 * Detects off-platform contact / payment leaks in chat and in-call text.
 * Masks PII in stored/displayed bodies; UI still gets leakWarned.
 *
 * @author code.papu
 */
public final class ContactLeakDetector {

	private static final Pattern EMAIL = Pattern.compile(
		"(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b");
	private static final Pattern PHONE = Pattern.compile(
		"(?i)(\\+\\d{1,3}[\\s-]?)?(\\b\\d{10}\\b|\\b\\d{5}[\\s-]?\\d{5}\\b)");
	private static final Pattern HANDLE_OR_APP = Pattern.compile(
		"(?i)\\b(whatsapp|wa\\.me|telegram|t\\.me|signal|discord\\.gg|instagram\\.com|insta\\b|"
			+ "snapchat|fb\\.me|facebook\\.com|linkedin\\.com|twitter\\.com|x\\.com/|"
			+ "paytm|gpay|phonepe|upi|pay outside|dm me on|add me on|call me on|"
			+ "my number is|my email is|mail me at)\\b");
	private static final Pattern AT_HANDLE = Pattern.compile("(?i)(^|\\s)@[A-Za-z0-9._]{3,}\\b");

	private ContactLeakDetector() {
	}

	public static boolean containsLeak(String text) {
		if (text == null || text.isBlank()) {
			return false;
		}
		return EMAIL.matcher(text).find()
			|| PHONE.matcher(text).find()
			|| HANDLE_OR_APP.matcher(text).find()
			|| AT_HANDLE.matcher(text).find();
	}

	public static String mask(String text) {
		if (text == null) {
			return "";
		}
		String t = EMAIL.matcher(text).replaceAll("[email hidden]");
		t = PHONE.matcher(t).replaceAll("[number hidden]");
		return t;
	}

	public static String userWarning() {
		return "Don’t share phone, email, WhatsApp, Telegram, Instagram, or UPI here — "
			+ "stay inside The Buddies. Platonic meetups only.";
	}
}

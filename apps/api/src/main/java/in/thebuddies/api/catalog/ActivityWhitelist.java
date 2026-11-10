package in.thebuddies.api.catalog;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Platonic activity codes allowed on profiles (server-enforced).
 *
 * @author code.papu
 */
public final class ActivityWhitelist {

	private static final Set<String> ALLOWED = Set.of(
		"GYM",
		"DINNER_PUBLIC",
		"WALK",
		"STUDY",
		"MOVIE",
		"MALL",
		"EVENT_GUEST",
		"CAFE",
		"TEMPLE_FAIR",
		"LIBRARY",
		"LANGUAGE_PRACTICE",
		"PHOTO_WALK",
		"SPORTS",
		"PET_WALK",
		"AIRPORT_MEET");

	private ActivityWhitelist() {
	}

	public static Set<String> all() {
		return ALLOWED;
	}

	public static String normalizeCsv(String raw) {
		if (raw == null || raw.isBlank()) {
			return "";
		}
		Set<String> cleaned = new LinkedHashSet<>();
		for (String part : raw.split("[,|]")) {
			String code = part.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
			if (code.isEmpty()) {
				continue;
			}
			if (!ALLOWED.contains(code)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Activity not on whitelist: " + code);
			}
			cleaned.add(code);
		}
		return cleaned.stream().collect(Collectors.joining(","));
	}

	public static Set<String> parse(String csv) {
		if (csv == null || csv.isBlank()) {
			return Set.of();
		}
		return Arrays.stream(csv.split(","))
			.map(String::trim)
			.filter(s -> !s.isEmpty())
			.collect(Collectors.toCollection(LinkedHashSet::new));
	}
}

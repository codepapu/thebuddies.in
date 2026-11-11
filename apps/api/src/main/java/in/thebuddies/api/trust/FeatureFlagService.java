package in.thebuddies.api.trust;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/**
 * Kill switches + maintenance mode.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class FeatureFlagService {

	private final FeatureFlagRepository flags;

	@Transactional(readOnly = true)
	public boolean isEnabled(String key) {
		return flags.findByFlagKey(key).map(FeatureFlag::isEnabled).orElse(true);
	}

	@Transactional(readOnly = true)
	public void assertEnabled(String key, String message) {
		if (!isEnabled(key)) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message);
		}
	}

	@Transactional(readOnly = true)
	public void assertNotMaintenance() {
		if (flags.findByFlagKey("MAINTENANCE_MODE").map(FeatureFlag::isEnabled).orElse(false)) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Maintenance mode — try again later");
		}
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> list() {
		return flags.findAll().stream().map(f -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("key", f.getFlagKey());
			m.put("cityCode", f.getCityCode() == null ? "" : f.getCityCode());
			m.put("enabled", f.isEnabled());
			m.put("note", f.getNote() == null ? "" : f.getNote());
			return m;
		}).toList();
	}

	@Transactional
	public Map<String, Object> set(String key, boolean enabled) {
		FeatureFlag f = flags.findByFlagKey(key)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown flag"));
		f.setEnabled(enabled);
		flags.save(f);
		return Map.of("key", key, "enabled", enabled);
	}
}

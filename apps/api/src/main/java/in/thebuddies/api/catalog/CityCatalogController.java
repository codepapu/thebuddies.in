package in.thebuddies.api.catalog;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

/**
 * City 1 config + localities + S-bands.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
public class CityCatalogController {

	private static final double COMMISSION_DRAFT = 0.18;

	private final CityRepository cities;
	private final LocalityRepository localities;
	private final PriceBandRepository bands;

	@GetMapping
	public List<Map<String, Object>> list() {
		return cities.findByActiveTrueOrderByNameAsc().stream().map(this::cityView).toList();
	}

	@GetMapping("/{code}")
	public Map<String, Object> detail(@PathVariable String code) {
		City city = cities.findByCodeIgnoreCase(code)
			.orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
				org.springframework.http.HttpStatus.NOT_FOUND, "City not found"));
		Map<String, Object> out = cityView(city);
		out.put("localities", localities.findByCityIdOrderByNameAsc(city.getId()).stream().map(this::locView).toList());
		out.put("bands", bands.findByCityIdOrderByBandAsc(city.getId()).stream().map(this::bandView).toList());
		out.put("commissionDraftPercent", (int) (COMMISSION_DRAFT * 100));
		out.put("youEarnPlaceholder", "You earn ~" + (int) ((1 - COMMISSION_DRAFT) * 100) + "% after platform fee (draft)");
		return out;
	}

	@GetMapping("/{code}/suggest-rate")
	public Map<String, Object> suggest(
		@PathVariable String code,
		@RequestParam(defaultValue = "GYM") String activity,
		@RequestParam(required = false) String locality,
		@RequestParam(defaultValue = "GOLD") String tier) {
		City city = cities.findByCodeIgnoreCase(code)
			.orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
				org.springframework.http.HttpStatus.NOT_FOUND, "City not found"));
		List<PriceBand> cityBands = bands.findByCityIdOrderByBandAsc(city.getId());
		PriceBand s2 = cityBands.stream().filter(b -> "S2".equals(b.getBand())).findFirst().orElse(null);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("city", city.getName());
		out.put("activity", activity);
		out.put("locality", locality == null ? "" : locality);
		out.put("tier", tier);
		out.put("suggestedCopy", "Dinner · Koramangala · Gold → ₹400–₹999".replace("Dinner", activity)
			.replace("Koramangala", locality == null || locality.isBlank() ? "Indiranagar" : locality)
			.replace("Gold", tier)
			.replace("₹400–₹999", s2 == null ? "₹400–₹999" : ("₹" + s2.getMinInr() + "–₹" + s2.getMaxInr())));
		out.put("band", s2 == null ? Map.of() : bandView(s2));
		int boost = localities.findByCityIdOrderByNameAsc(city.getId()).stream()
			.filter(l -> locality != null && l.getName().equalsIgnoreCase(locality))
			.map(Locality::getPremiumBoostPercent)
			.findFirst()
			.orElse(0);
		out.put("localityBoostPercent", boost);
		return out;
	}

	private Map<String, Object> cityView(City c) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", c.getId().toString());
		m.put("code", c.getCode());
		m.put("name", c.getName());
		m.put("timezone", c.getTimezone());
		return m;
	}

	private Map<String, Object> locView(Locality l) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", l.getId().toString());
		m.put("name", l.getName());
		m.put("premiumBoostPercent", l.getPremiumBoostPercent());
		m.put("approxLat", l.getApproxLat());
		m.put("approxLng", l.getApproxLng());
		return m;
	}

	private Map<String, Object> bandView(PriceBand b) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("band", b.getBand());
		m.put("minInr", b.getMinInr());
		m.put("maxInr", b.getMaxInr());
		return m;
	}
}

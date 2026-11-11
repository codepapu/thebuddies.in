package in.thebuddies.api.pay;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * “You earn ₹X after fee” before companion accepts.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class EarningsPreviewService {

	private final PaymentProperties props;

	public Map<String, Object> preview(int amountPaise, String whoPays) {
		int commission = amountPaise * props.getCommissionPercent() / 100;
		int companion = amountPaise - commission;
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("grossPaise", amountPaise);
		m.put("commissionPercent", props.getCommissionPercent());
		m.put("commissionPaise", commission);
		m.put("youEarnPaise", companion);
		m.put("youEarnInr", companion / 100.0);
		m.put("whoPaysVenue", whoPays == null || whoPays.isBlank() ? "EACH_OWN" : whoPays);
		m.put("note", "Same fee rules for every gender. Marketplace, not employer.");
		return m;
	}
}

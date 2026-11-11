package in.thebuddies.api.pay;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Local/dev orders without calling Razorpay.
 *
 * @author code.papu
 */
@Component
@ConditionalOnProperty(name = "app.payments.razorpay-enabled", havingValue = "false", matchIfMissing = true)
public class StubRazorpayGateway implements RazorpayGateway {

	@Override
	public Map<String, Object> createOrder(int amountPaise, String currency, String receipt, String notes) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", "order_stub_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14));
		m.put("amount", amountPaise);
		m.put("currency", currency);
		m.put("receipt", receipt);
		m.put("status", "created");
		m.put("provider", "STUB");
		return m;
	}

	@Override
	public boolean isLive() {
		return false;
	}
}

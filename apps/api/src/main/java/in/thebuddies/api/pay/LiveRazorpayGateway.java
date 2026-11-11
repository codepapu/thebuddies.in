package in.thebuddies.api.pay;

import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

/**
 * Razorpay Orders via official OSS Java SDK ({@code com.razorpay:razorpay-java}).
 * Use {@code rzp_test_…} keys for test mode; live keys need company entity.
 *
 * @author code.papu
 * @see <a href="https://github.com/razorpay/razorpay-java">razorpay/razorpay-java</a>
 */
@Component
@ConditionalOnProperty(name = "app.payments.razorpay-enabled", havingValue = "true")
public class LiveRazorpayGateway implements RazorpayGateway {

	private final PaymentProperties props;
	private final RazorpayClient client;

	public LiveRazorpayGateway(PaymentProperties props) throws RazorpayException {
		this.props = props;
		this.client = new RazorpayClient(props.getRazorpayKeyId(), props.getRazorpayKeySecret());
	}

	@Override
	public Map<String, Object> createOrder(int amountPaise, String currency, String receipt, String notes) {
		try {
			JSONObject orderRequest = new JSONObject();
			orderRequest.put("amount", amountPaise);
			orderRequest.put("currency", currency == null || currency.isBlank() ? "INR" : currency);
			orderRequest.put("receipt", receipt);
			JSONObject noteObj = new JSONObject();
			noteObj.put("note", notes == null ? "" : notes);
			orderRequest.put("notes", noteObj);

			Order order = client.orders.create(orderRequest);
			Map<String, Object> res = new LinkedHashMap<>();
			res.put("id", order.get("id"));
			res.put("entity", order.get("entity"));
			res.put("amount", order.get("amount"));
			res.put("currency", order.get("currency"));
			res.put("receipt", order.get("receipt"));
			res.put("status", order.get("status"));
			res.put("provider", "RAZORPAY");
			res.put("mode", testMode() ? "test" : "live");
			return res;
		}
		catch (RazorpayException e) {
			throw new IllegalStateException("Razorpay order failed: " + e.getMessage(), e);
		}
	}

	@Override
	public boolean isLive() {
		return true;
	}

	private boolean testMode() {
		String key = props.getRazorpayKeyId();
		return key != null && key.startsWith("rzp_test_");
	}
}

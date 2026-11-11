package in.thebuddies.api.pay;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Live Razorpay Orders API when app.payments.razorpay-enabled=true.
 *
 * @author code.papu
 */
@Component
@ConditionalOnProperty(name = "app.payments.razorpay-enabled", havingValue = "true")
public class LiveRazorpayGateway implements RazorpayGateway {

	private final PaymentProperties props;
	private final RestClient client;

	public LiveRazorpayGateway(PaymentProperties props) {
		this.props = props;
		String basic = Base64.getEncoder().encodeToString(
			(props.getRazorpayKeyId() + ":" + props.getRazorpayKeySecret()).getBytes(StandardCharsets.UTF_8));
		this.client = RestClient.builder()
			.baseUrl("https://api.razorpay.com/v1")
			.defaultHeader("Authorization", "Basic " + basic)
			.build();
	}

	@Override
	@SuppressWarnings("unchecked")
	public Map<String, Object> createOrder(int amountPaise, String currency, String receipt, String notes) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("amount", amountPaise);
		body.put("currency", currency);
		body.put("receipt", receipt);
		body.put("notes", Map.of("note", notes == null ? "" : notes));
		Map<String, Object> res = client.post()
			.uri("/orders")
			.contentType(MediaType.APPLICATION_JSON)
			.body(body)
			.retrieve()
			.body(Map.class);
		if (res == null) {
			throw new IllegalStateException("Empty Razorpay order response");
		}
		res.put("provider", "RAZORPAY");
		return res;
	}

	@Override
	public boolean isLive() {
		return true;
	}
}

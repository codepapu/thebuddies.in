package in.thebuddies.api.pay;

import java.util.Map;

/**
 * Create Razorpay orders — stub when keys off.
 *
 * @author code.papu
 */
public interface RazorpayGateway {

	Map<String, Object> createOrder(int amountPaise, String currency, String receipt, String notes);

	boolean isLive();
}

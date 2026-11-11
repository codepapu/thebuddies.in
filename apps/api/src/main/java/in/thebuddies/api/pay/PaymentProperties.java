package in.thebuddies.api.pay;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Env-gated Razorpay / SMS / DigiLocker. Secrets never committed.
 *
 * @author code.papu
 */
@ConfigurationProperties(prefix = "app.payments")
public class PaymentProperties {

	private boolean razorpayEnabled = false;
	private String razorpayKeyId = "";
	private String razorpayKeySecret = "";
	private String razorpayWebhookSecret = "";
	private int commissionPercent = 18;
	private int minPayoutPaise = 50_000;
	private boolean companyEntityReady = false;
	private boolean smsEnabled = false;
	private String smsProvider = "NONE";
	private int smsBudgetCapPerDay = 0;
	private boolean digilockerEnabled = false;

	public boolean isRazorpayEnabled() {
		return razorpayEnabled;
	}

	public void setRazorpayEnabled(boolean razorpayEnabled) {
		this.razorpayEnabled = razorpayEnabled;
	}

	public String getRazorpayKeyId() {
		return razorpayKeyId;
	}

	public void setRazorpayKeyId(String razorpayKeyId) {
		this.razorpayKeyId = razorpayKeyId;
	}

	public String getRazorpayKeySecret() {
		return razorpayKeySecret;
	}

	public void setRazorpayKeySecret(String razorpayKeySecret) {
		this.razorpayKeySecret = razorpayKeySecret;
	}

	public String getRazorpayWebhookSecret() {
		return razorpayWebhookSecret;
	}

	public void setRazorpayWebhookSecret(String razorpayWebhookSecret) {
		this.razorpayWebhookSecret = razorpayWebhookSecret;
	}

	public int getCommissionPercent() {
		return commissionPercent;
	}

	public void setCommissionPercent(int commissionPercent) {
		this.commissionPercent = commissionPercent;
	}

	public int getMinPayoutPaise() {
		return minPayoutPaise;
	}

	public void setMinPayoutPaise(int minPayoutPaise) {
		this.minPayoutPaise = minPayoutPaise;
	}

	public boolean isCompanyEntityReady() {
		return companyEntityReady;
	}

	public void setCompanyEntityReady(boolean companyEntityReady) {
		this.companyEntityReady = companyEntityReady;
	}

	public boolean isSmsEnabled() {
		return smsEnabled;
	}

	public void setSmsEnabled(boolean smsEnabled) {
		this.smsEnabled = smsEnabled;
	}

	public String getSmsProvider() {
		return smsProvider;
	}

	public void setSmsProvider(String smsProvider) {
		this.smsProvider = smsProvider;
	}

	public int getSmsBudgetCapPerDay() {
		return smsBudgetCapPerDay;
	}

	public void setSmsBudgetCapPerDay(int smsBudgetCapPerDay) {
		this.smsBudgetCapPerDay = smsBudgetCapPerDay;
	}

	public boolean isDigilockerEnabled() {
		return digilockerEnabled;
	}

	public void setDigilockerEnabled(boolean digilockerEnabled) {
		this.digilockerEnabled = digilockerEnabled;
	}

	/**
	 * Checkout against Razorpay is allowed when enabled + keys present.
	 * Test keys ({@code rzp_test_…}) work without a company entity.
	 * Live keys require {@code company-entity-ready=true}.
	 */
	public boolean liveCheckoutAllowed() {
		if (!razorpayEnabled || razorpayKeyId == null || razorpayKeyId.isBlank()
			|| razorpayKeySecret == null || razorpayKeySecret.isBlank()) {
			return false;
		}
		boolean testKey = razorpayKeyId.startsWith("rzp_test_");
		return testKey || companyEntityReady;
	}
}

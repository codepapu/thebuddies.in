package in.thebuddies.api.identity;

/**
 * Delivers OTP via email channel only (never SMS).
 *
 * @author code.papu
 */
public interface OtpMailer {

	void sendOtp(String email, String code);
}

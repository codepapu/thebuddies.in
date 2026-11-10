package in.thebuddies.api.identity;

/**
 * Limits OTP request frequency per email.
 *
 * @author code.papu
 */
public interface OtpRateLimiter {

	void checkAndRecord(String emailNormalized);
}

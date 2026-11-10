package in.thebuddies.api.identity;

/**
 * Delivers email OTP and transactional notices (never SMS).
 *
 * @author code.papu
 */
public interface OtpMailer {

	void sendOtp(String email, String code);

	default void sendNotice(String email, String subject, String body) {
		sendOtp(email, subject + " | " + body);
	}
}

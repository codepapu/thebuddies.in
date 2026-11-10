package in.thebuddies.api.identity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Local/dev mailer — logs OTP (Mailpit not required). Never use in production.
 *
 * @author code.papu
 */
@Component
@Profile("local")
public class LoggingOtpMailer implements OtpMailer {

	private static final Logger log = LoggerFactory.getLogger(LoggingOtpMailer.class);

	@Override
	public void sendOtp(String email, String code) {
		log.info("DEV OTP for {} is {} (email channel — check logs or Mailpit when enabled)", email, code);
	}

	@Override
	public void sendNotice(String email, String subject, String body) {
		log.info("DEV notice to {} | {} | {}", email, subject, body);
	}
}

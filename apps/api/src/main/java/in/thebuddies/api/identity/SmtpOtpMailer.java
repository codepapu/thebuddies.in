package in.thebuddies.api.identity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Sends OTP through SMTP (Mailpit in docker compose).
 *
 * @author code.papu
 */
@Component
@Profile("docker")
public class SmtpOtpMailer implements OtpMailer {

	private static final Logger log = LoggerFactory.getLogger(SmtpOtpMailer.class);

	private final JavaMailSender mailSender;
	private final String from;

	public SmtpOtpMailer(
		JavaMailSender mailSender,
		@Value("${app.mail.from:noreply@thebuddies.in}") String from) {
		this.mailSender = mailSender;
		this.from = from;
	}

	@Override
	public void sendOtp(String email, String code) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(email);
		message.setSubject("The Buddies login code");
		message.setText("Your The Buddies login code is: " + code + "\n\nIt expires in 10 minutes.\n");
		mailSender.send(message);
		log.info("OTP emailed to {}", email);
	}

	@Override
	public void sendNotice(String email, String subject, String body) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(email);
		message.setSubject(subject);
		message.setText(body);
		mailSender.send(message);
		log.info("Notice emailed to {} ({})", email, subject);
	}
}

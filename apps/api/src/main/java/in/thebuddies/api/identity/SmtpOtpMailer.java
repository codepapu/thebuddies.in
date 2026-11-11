package in.thebuddies.api.identity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Sends OTP through SMTP (Mailpit in docker compose).
 *
 * @author code.papu
 */
@Slf4j
@Component
@Profile("docker")
@RequiredArgsConstructor
public class SmtpOtpMailer implements OtpMailer {

	private final JavaMailSender mailSender;

	@Value("${app.mail.from:noreply@thebuddies.in}")
	private final String from;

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

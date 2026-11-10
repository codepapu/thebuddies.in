package in.thebuddies.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * The Buddies API entrypoint.
 *
 * @author code.papu
 */
@SpringBootApplication
@EnableScheduling
public class TheBuddiesApplication {

	public static void main(String[] args) {
		SpringApplication.run(TheBuddiesApplication.class, args);
	}
}

package in.thebuddies.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * springdoc OpenAPI metadata.
 *
 * @author code.papu
 */
@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI theBuddiesOpenApi() {
		return new OpenAPI()
			.info(new Info()
				.title("The Buddies API")
				.description("Platonic companion marketplace — thebuddies.in")
				.version("0.0.1"));
	}
}

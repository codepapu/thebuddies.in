package in.thebuddies.api.pay;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author code.papu
 */
@Configuration
@EnableConfigurationProperties(PaymentProperties.class)
public class PayConfig {
}

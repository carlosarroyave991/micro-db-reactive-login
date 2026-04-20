package microservice.user.reactive.login.infraestructure.driven.feign;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Feign;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expone un proxy {@link LoginAuthFeignClient} contra {@code login.feign.base-url}.
 * Desactivar con {@code login.feign.enabled=false} (p. ej. tests u otros micros que solo copian el contrato).
 */
@Configuration
@ConditionalOnProperty(name = "login.feign.enabled", havingValue = "true", matchIfMissing = true)
public class LoginAuthFeignClientConfiguration {

    @Bean
    public LoginAuthFeignClient loginAuthFeignClient(
            ObjectMapper objectMapper,
            @Value("${login.feign.base-url}") String baseUrl) {
        return Feign.builder()
                .encoder(new JacksonEncoder(objectMapper))
                .decoder(new JacksonDecoder(objectMapper))
                .target(LoginAuthFeignClient.class, baseUrl);
    }
}

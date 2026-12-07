package client;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InternalServiceAuthConfig {
    @Bean
    RequestInterceptor internalServiceTokenInterceptor(
            @Value("${internal.service-token}") String internalToken) {
        return template -> template.header("X-Internal-Service-Token", internalToken);
    }
}

package config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    /** "Try it out" calls go through the API Gateway (the only entry point), with the JWT from the Authorize button. */
    @Bean
    OpenAPI openAPI(@Value("${gateway.public-url}") String gatewayUrl) {
        return new OpenAPI()
            .info(new Info().title("PlayVault - Inventory Service").version("1.0"))
            .addServersItem(new Server().url(gatewayUrl))
            .components(new Components().addSecuritySchemes("bearer",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}

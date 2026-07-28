package io.github.springsearchkit.rest.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI springSearchKitOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SpringSearchKit API")
                        .description("Open-source search infrastructure toolkit for Spring Boot applications")
                        .version("v0.1.0"));
    }
}

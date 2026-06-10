package com.retailer.rewards.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class that customises the SpringDoc OpenAPI metadata exposed
 * at {@code /api-docs} and the Swagger UI at {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Provides a custom {@link OpenAPI} bean with project title, version, and
     * contact information for the Swagger UI.
     *
     * @return the configured {@link OpenAPI} instance
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Customer Rewards Program API")
                        .version("1.0.0")
                        .description("RESTful API for calculating customer reward points "
                                     + "based on recorded purchase transactions.")
                        .contact(new Contact()
                                .name("Retailer Dev Team")));
    }
}

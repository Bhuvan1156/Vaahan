package com.vahaan.treasury.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI treasuryServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Vahaan-Connect Treasury Service API")
                        .description("Treasury and Settlement Service for vehicle tax calculation, " +
                                "subscription management, GST calculation, and vehicle details management. " +
                                "This service handles inter-state vehicle mobility tax calculations including " +
                                "NOC processing, tax refunds, and vehicle re-registration.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Vahaan-Connect Team")
                                .email("support@vahaan-connect.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://vahaan-connect.com")));
    }
}


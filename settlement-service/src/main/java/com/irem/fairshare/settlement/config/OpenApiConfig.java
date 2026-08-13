package com.irem.fairshare.settlement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI settlementServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("FairShare — Settlement Service")
                .version("1.0.0")
                .description("Settlement saga: request, confirm, reject and expiry."));
    }
}

package com.irem.fairshare.expense.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI expenseServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("FairShare — Expense Service")
                .version("1.0.0")
                .description("Groups, expenses, split calculation and pairwise balances."));
    }
}

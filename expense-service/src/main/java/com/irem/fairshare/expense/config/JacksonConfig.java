package com.irem.fairshare.expense.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ensures {@link java.time.Instant} and friends serialize as ISO-8601 strings
 * (not numeric timestamps) in both HTTP responses and outbox payloads.
 */
@Configuration
public class JacksonConfig {

    @Bean
    Jackson2ObjectMapperBuilderCustomizer javaTimeCustomizer() {
        return builder -> builder.modules(new JavaTimeModule())
                .featuresToDisable(
                        com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /** Explicit mapper bean for services that inject {@link ObjectMapper} directly (outbox). */
    @Bean
    ObjectMapper objectMapper(Jackson2ObjectMapperBuilderCustomizer customizer) {
        var builder = new org.springframework.http.converter.json.Jackson2ObjectMapperBuilder();
        customizer.customize(builder);
        return builder.build();
    }
}

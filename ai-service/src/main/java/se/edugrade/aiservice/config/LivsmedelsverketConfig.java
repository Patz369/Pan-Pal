package se.edugrade.aiservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class LivsmedelsverketConfig {

    /**
     * RestClient för Livsmedelsverkets öppna API.
     *
     * Dokumentation:
     * https://dataportal.livsmedelsverket.se/livsmedel/swagger/index.html
     */
    @Bean
    public RestClient livsmedelsverketRestClient(
            RestClient.Builder builder,
            @Value("${livsmedelsverket.base-url:https://dataportal.livsmedelsverket.se/livsmedel}")
            String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .build();
    }
}

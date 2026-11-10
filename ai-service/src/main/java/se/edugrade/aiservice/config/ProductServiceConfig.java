package se.edugrade.aiservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class ProductServiceConfig {

    /**
     * Egen RestClient för product-service, så att den inte blandas ihop
     * med OpenRouter-klienten.
     *
     * base-url sätts i application.yml:
     *   lokalt  -> http://localhost:8082
     *   Docker  -> http://product-service:8080
     */
    @Bean
    public RestClient productServiceRestClient(
            RestClient.Builder builder,
            @Value("${product-service.base-url}") String baseUrl,
            @Value("${product-service.timeout-ms:3000}") long timeoutMs) {

        Duration timeout = Duration.ofMillis(timeoutMs);

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}

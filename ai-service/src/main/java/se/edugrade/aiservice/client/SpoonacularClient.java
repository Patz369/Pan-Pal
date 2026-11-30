package se.edugrade.aiservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import se.edugrade.aiservice.dto.FoodTextResponse;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class SpoonacularClient {

    private final RestClient restClient;
    private final String apiKey;

    public SpoonacularClient(RestClient.Builder builder,
                             @Value("${spoonacular.base-url}") String baseUrl,
                             @Value("${spoonacular.api-key}") String apiKey) {
        Duration timeout = Duration.ofSeconds(5);
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);
        this.restClient = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
        this.apiKey = apiKey;
    }

    public FoodTextResponse randomTrivia() {
        return fetch("/food/trivia/random");
    }

    public FoodTextResponse randomJoke() {
        return fetch("/food/jokes/random");
    }

    private FoodTextResponse fetch(String path) {
        if (apiKey.isBlank()) {
            throw unavailable(HttpStatus.SERVICE_UNAVAILABLE);
        }

        ResponseEntity<FoodTextResponse> response;
        try {
            response = restClient.get()
                    .uri(path)
                    .header("x-api-key", apiKey)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toEntity(FoodTextResponse.class);
        } catch (RestClientException exception) {
            throw unavailable(HttpStatus.BAD_GATEWAY);
        }

        FoodTextResponse body = response.getBody();
        if (!response.getStatusCode().is2xxSuccessful() || body == null || body.text() == null || body.text().isBlank()) {
            throw unavailable(HttpStatus.BAD_GATEWAY);
        }
        return body;
    }

    private ResponseStatusException unavailable(HttpStatus status) {
        var error = new ResponseStatusException(status, "Kunde inte hämta innehåll från Spoonacular.");
        error.getBody().setProperty("code", "FOOD_CONTENT_UNAVAILABLE");
        return error;
    }
}

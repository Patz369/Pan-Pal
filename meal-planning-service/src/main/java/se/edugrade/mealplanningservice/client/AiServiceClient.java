package se.edugrade.mealplanningservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;

import java.util.Map;

@Component
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(RestClient.Builder builder,
                           @Value("${ai.base-url:http://localhost:8083}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public AiRecipeResponse generateRecipe(String preferences, int portions) {
        return restClient.post()
                .uri("/api/ai/recipe")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("preferences", preferences, "portions", portions))
                .retrieve()
                .body(AiRecipeResponse.class);
    }
}

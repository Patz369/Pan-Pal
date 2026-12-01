package se.edugrade.mealplanningservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;

import java.util.List;
import java.util.Map;

@Component
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(RestClient.Builder builder,
                           @Value("${ai.base-url:http://localhost:8083}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    // POST /api/ai/recipes tar emot { "message", "preferences" } och svarar med ett Recipe.
    // preferences styr vilka produkter ai-service filtrerar bort, enligt docs/contracts/recipe.md.
    public AiRecipeResponse generateRecipe(String wish, List<String> preferences, int portions) {
        return restClient.post()
                .uri("/api/ai/recipes")
                .headers(headers -> headers.setBearerAuth(currentAccessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "message", message(wish, preferences, portions),
                        "preferences", preferences == null ? List.of() : preferences))
                .retrieve()
                .body(AiRecipeResponse.class);
    }

    // Utan kostpreferenser, samma anrop som tidigare
    public AiRecipeResponse generateRecipe(String wish, int portions) {
        return generateRecipe(wish, List.of(), portions);
    }

    // Samma format som frontendens buildPrompt, så att AI:n får likadana önskemål
    private static String message(String wish, List<String> preferences, int portions) {
        StringBuilder message = new StringBuilder(wish == null ? "" : wish.trim());
        if (preferences != null && !preferences.isEmpty()) {
            message.append("\nKostpreferenser: ").append(String.join(", ", preferences));
        }
        message.append("\nAntal portioner: ").append(portions);
        // Den här vägen skickar alltid svenska, språkvalet finns bara i frontend
        message.append("\nSvarsspråk: svenska");
        return message.toString();
    }

    private String currentAccessToken() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt && jwt.isAuthenticated()) {
            return jwt.getToken().getTokenValue();
        }
        throw new AuthenticationCredentialsNotFoundException("An authenticated JWT is required for ai-service");
    }
}

package se.edugrade.mealplanningservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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

    // POST /api/ai/recipes tar emot { "message" } och svarar med ett Recipe
    public AiRecipeResponse generateRecipe(String preferences, int portions) {
        return restClient.post()
                .uri("/api/ai/recipes")
                .headers(headers -> headers.setBearerAuth(currentAccessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("message", message(preferences, portions)))
                .retrieve()
                .body(AiRecipeResponse.class);
    }

    // Samma format som frontendens buildPrompt, så att AI:n får likadana önskemål
    private static String message(String preferences, int portions) {
        String wish = preferences == null ? "" : preferences.trim();
        return wish + "\nAntal portioner: " + portions;
    }

    private String currentAccessToken() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt && jwt.isAuthenticated()) {
            return jwt.getToken().getTokenValue();
        }
        throw new AuthenticationCredentialsNotFoundException("An authenticated JWT is required for ai-service");
    }
}

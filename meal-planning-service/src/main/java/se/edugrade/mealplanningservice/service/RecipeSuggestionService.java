package se.edugrade.mealplanningservice.service;

import org.springframework.stereotype.Service;
import se.edugrade.mealplanningservice.client.AiServiceClient;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;
import se.edugrade.mealplanningservice.dto.RecipeSuggestionRequest;

import java.util.List;

/**
 * Tar emot ett receptförslag och skickar vidare önskemål, kostpreferenser och portioner till ai-service.
 * Kostpreferenserna valideras i RecipeSuggestionRequest innan metoden nås.
 */
@Service
public class RecipeSuggestionService {

    private final AiServiceClient aiServiceClient;

    public RecipeSuggestionService(AiServiceClient aiServiceClient) {
        this.aiServiceClient = aiServiceClient;
    }

    public AiRecipeResponse suggestRecipe(RecipeSuggestionRequest request) {
        List<String> preferences = request.preferences() == null ? List.of() : request.preferences();
        return aiServiceClient.generateRecipe(request.message(), preferences, request.portions());
    }
}

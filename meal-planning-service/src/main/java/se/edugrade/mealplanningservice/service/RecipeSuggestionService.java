package se.edugrade.mealplanningservice.service;

import org.springframework.stereotype.Service;
import se.edugrade.mealplanningservice.client.AiServiceClient;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;
import se.edugrade.mealplanningservice.dto.RecipeSuggestionRequest;

import java.util.List;

/**
 * Tar emot ett receptförslag, validerar kostpreferenserna och skickar vidare till ai-service.
 */
@Service
public class RecipeSuggestionService {

    private final DietPreferenceValidator dietPreferenceValidator;
    private final AiServiceClient aiServiceClient;

    public RecipeSuggestionService(DietPreferenceValidator dietPreferenceValidator, AiServiceClient aiServiceClient) {
        this.dietPreferenceValidator = dietPreferenceValidator;
        this.aiServiceClient = aiServiceClient;
    }

    public AiRecipeResponse suggestRecipe(RecipeSuggestionRequest request) {
        List<String> preferences = dietPreferenceValidator.validate(request.preferences());
        return aiServiceClient.generateRecipe(message(request.wish(), preferences), request.portions());
    }

    // Samma format som frontendens buildPrompt, så att AI:n får likadana önskemål
    private static String message(String wish, List<String> preferences) {
        String trimmedWish = wish.trim();
        if (preferences.isEmpty()) {
            return trimmedWish;
        }
        return trimmedWish + "\nKostpreferenser: " + String.join(", ", preferences);
    }
}

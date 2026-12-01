package se.edugrade.mealplanningservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.edugrade.mealplanningservice.client.AiServiceClient;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;
import se.edugrade.mealplanningservice.dto.RecipeSuggestionRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class RecipeSuggestionServiceTest {

    private final AiServiceClient aiServiceClient = mock(AiServiceClient.class);
    private final RecipeSuggestionService service =
            new RecipeSuggestionService(new DietPreferenceValidator(), aiServiceClient);

    @Test
    @DisplayName("Validerade preferenser skickas till ai-service i samma format som frontendens prompt")
    void sendsValidatedPreferencesToAiService() {
        var recipe = new AiRecipeResponse("Gryta", 4, "Koka.", List.of());
        when(aiServiceClient.generateRecipe("Gryta\nKostpreferenser: vegetarisk, glutenfri", 4)).thenReturn(recipe);

        var request = new RecipeSuggestionRequest("Gryta", List.of("Vegetarisk", "glutenfri"), 4);
        AiRecipeResponse response = service.suggestRecipe(request);

        assertThat(response).isSameAs(recipe);
        verify(aiServiceClient).generateRecipe("Gryta\nKostpreferenser: vegetarisk, glutenfri", 4);
    }

    @Test
    @DisplayName("Utan preferenser skickas bara önskemålet vidare")
    void sendsWishOnlyWhenNoPreferences() {
        var recipe = new AiRecipeResponse("Gryta", 2, "Koka.", List.of());
        when(aiServiceClient.generateRecipe("Gryta", 2)).thenReturn(recipe);

        var request = new RecipeSuggestionRequest("  Gryta  ", List.of(), 2);

        assertThat(service.suggestRecipe(request)).isSameAs(recipe);
        verify(aiServiceClient).generateRecipe("Gryta", 2);
    }

    @Test
    @DisplayName("Vid ogiltig preferens anropas inte ai-service alls")
    void doesNotCallAiServiceWhenPreferenceIsUnknown() {
        var request = new RecipeSuggestionRequest("Gryta", List.of("glass"), 4);

        assertThatThrownBy(() -> service.suggestRecipe(request))
                .isInstanceOf(RecipeSaveException.class);

        verifyNoInteractions(aiServiceClient);
    }
}

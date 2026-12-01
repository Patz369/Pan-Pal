package se.edugrade.mealplanningservice.service;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.edugrade.mealplanningservice.client.AiServiceClient;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;
import se.edugrade.mealplanningservice.dto.RecipeSuggestionRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RecipeSuggestionServiceTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final AiServiceClient aiServiceClient = mock(AiServiceClient.class);
    private final RecipeSuggestionService service = new RecipeSuggestionService(aiServiceClient);

    @Test
    @DisplayName("Giltiga preferenser skickas både i meddelandet och som eget fält till ai-service")
    void sendsValidatedPreferencesToAiService() {
        var recipe = new AiRecipeResponse("Gryta", 4, "Koka.", List.of());
        when(aiServiceClient.generateRecipe("Gryta", List.of("vegetarisk", "glutenfri"), 4)).thenReturn(recipe);

        var request = new RecipeSuggestionRequest("Gryta", List.of("vegetarisk", "glutenfri"), 4);

        assertThat(validator.validate(request)).isEmpty();
        assertThat(service.suggestRecipe(request)).isSameAs(recipe);
        verify(aiServiceClient).generateRecipe("Gryta", List.of("vegetarisk", "glutenfri"), 4);
    }

    @Test
    @DisplayName("Utan preferenser skickas en tom lista vidare")
    void sendsEmptyPreferencesWhenNoneChosen() {
        var recipe = new AiRecipeResponse("Gryta", 2, "Koka.", List.of());
        when(aiServiceClient.generateRecipe("Gryta", List.of(), 2)).thenReturn(recipe);

        var request = new RecipeSuggestionRequest("Gryta", null, 2);

        assertThat(service.suggestRecipe(request)).isSameAs(recipe);
        verify(aiServiceClient).generateRecipe("Gryta", List.of(), 2);
    }

    @Test
    @DisplayName("Okänd kostpreferens stoppas av valideringen på fältet")
    void rejectsUnknownPreference() {
        var request = new RecipeSuggestionRequest("Gryta", List.of("glass"), 4);

        assertThat(validator.validate(request))
                .anySatisfy(violation -> {
                    assertThat(violation.getPropertyPath().toString()).isEqualTo("preferences[0].<list element>");
                    assertThat(violation.getMessage()).isEqualTo("Okänd kostpreferens");
                });
    }
}

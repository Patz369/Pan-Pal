package se.edugrade.mealplanningservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Det frontend skickar för att få ett receptförslag.
 * Kostpreferenserna kontrolleras i DietPreferenceValidator i stället för med annotationer,
 * så att felmeddelandet kan lista de giltiga värdena.
 */
public record RecipeSuggestionRequest(
        @NotBlank @Size(max = 3800) String wish,
        List<String> preferences,
        @Positive int portions
) {
}

package se.edugrade.mealplanningservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Det frontend skickar för att få ett receptförslag.
 * Samma fält och samma validering som anropet till ai-service i docs/contracts/recipe.md.
 * Ett okänt värde i preferences ger 400 VALIDATION_FAILED.
 */
public record RecipeSuggestionRequest(
        @NotBlank @Size(max = 4000) String message,
        List<@Pattern(regexp = "vegetarisk|vegansk|glutenfri|laktosfri",
                message = "Okänd kostpreferens") String> preferences,
        @Min(1) @Max(1000) int portions
) {
}

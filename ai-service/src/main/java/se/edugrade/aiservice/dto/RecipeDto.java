package se.edugrade.aiservice.dto;

import java.util.List;

/**
 * Ett recept som AI:n returnerar.
 *
 * ai-service ansvarar bara för att validera själva AI-svaret.
 * Pris, näring, portioner och kostnad hanteras i meal-planning-service.
 */
public record RecipeDto(
        String name,
        int portions,
        String instructions,
        List<RecipeIngredientDto> ingredients
) {
}

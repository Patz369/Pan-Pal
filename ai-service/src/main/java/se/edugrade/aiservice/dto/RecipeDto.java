package se.edugrade.aiservice.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ett recept som AI:n returnerar.
 *
 * AI:n ansvarar för namn, portioner, instruktioner och ingredienser.
 * Pris och näring beräknas i backend.
 */
public record RecipeDto(
        String name,
        int portions,
        String instructions,
        List<RecipeIngredientDto> ingredients,
        BigDecimal pricePerPortion,
        NutritionDto nutritionPerPortion
) {
}

package se.edugrade.aiservice.dto;

import java.math.BigDecimal;

/**
 * Näringsvärden per portion.
 */
public record NutritionDto(
        BigDecimal energyKcal,
        BigDecimal proteinGrams,
        BigDecimal carbohydrateGrams,
        BigDecimal fatGrams,
        BigDecimal saltGrams
) {
}

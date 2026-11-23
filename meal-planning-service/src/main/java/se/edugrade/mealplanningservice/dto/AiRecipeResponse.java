package se.edugrade.mealplanningservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/**
 * Receptet som ai-service svarar med från POST /api/ai/recipes.
 * Samma form som kontraktet Recipe: name, portions, instructions och ingredients.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AiRecipeResponse(String name, int portions, String instructions, List<Ingredient> ingredients) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ingredient(String articleNumber, String articleName, BigDecimal amount, String unit) {

    }
}

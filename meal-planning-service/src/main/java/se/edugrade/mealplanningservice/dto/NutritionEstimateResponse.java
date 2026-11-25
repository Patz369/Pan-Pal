package se.edugrade.mealplanningservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.List;

public record NutritionEstimateResponse(Status status, PerPortion perPortion, List<IngredientIssue> ingredientIssues) {
    public enum Status { COMPLETE, PARTIAL, UNAVAILABLE }

    public record PerPortion(Nutrient energyKcal, Nutrient proteinG, Nutrient carbohydratesG, Nutrient fatG) {
    }

    public record Nutrient(@JsonInclude(JsonInclude.Include.ALWAYS) BigDecimal value, boolean complete) {
    }

    public record IngredientIssue(int ingredientNumber, String articleNumber, Reason reason,
                                  List<String> missingNutrients) {
    }

    public enum Reason {
        UNKNOWN_ARTICLE, ARTICLE_NAME_MISMATCH, UNIT_MISMATCH, MISSING_NUTRITION_ESTIMATE,
        INCOMPATIBLE_BASIS, MISSING_NUTRIENT_VALUES
    }
}

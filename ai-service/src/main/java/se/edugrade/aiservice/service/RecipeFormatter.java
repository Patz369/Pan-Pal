package se.edugrade.aiservice.service;

import org.springframework.stereotype.Component;
import se.edugrade.aiservice.dto.NutritionDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.dto.RecipeIngredientDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Gör om typade recept till läsbar text för frontend.
 *
 * AI:n svarar med JSON, men användaren ska se vanliga recept.
 */
@Component
public class RecipeFormatter {

    public String format(List<RecipeDto> recipes) {
        if (recipes == null || recipes.isEmpty()) {
            return "Inga recept hittades.";
        }

        StringBuilder text = new StringBuilder();

        for (RecipeDto recipe : recipes) {
            text.append(recipe.name() == null ? "Recept" : recipe.name());
            text.append(" (").append(recipe.portions()).append(" portioner)\n");

            if (recipe.instructions() != null && !recipe.instructions().isBlank()) {
                text.append("Instruktioner:\n")
                        .append(recipe.instructions().trim())
                        .append("\n");
            }

            text.append("Ingredienser:\n");

            if (recipe.ingredients() != null) {
                for (RecipeIngredientDto ingredient : recipe.ingredients()) {
                    text.append("- ")
                            .append(ingredient.articleNumber());

                    if (ingredient.articleName() != null && !ingredient.articleName().isBlank()) {
                        text.append(": ").append(ingredient.articleName());
                    }

                    if (ingredient.amount() != null) {
                        text.append(", ").append(ingredient.amount().toPlainString());
                    }

                    if (ingredient.unit() != null && !ingredient.unit().isBlank()) {
                        text.append(" ").append(ingredient.unit());
                    }

                    text.append("\n");
                }
            }

            if (recipe.pricePerPortion() != null) {
                text.append("Pris per portion: ")
                        .append(recipe.pricePerPortion().toPlainString())
                        .append(" kr\n");
            }

            if (recipe.nutritionPerPortion() != null) {
                appendNutrition(text, recipe.nutritionPerPortion());
            } else {
                text.append("Näringsvärden: kunde inte beräknas.\n");
            }

            text.append("\n");
        }

        return text.toString().trim();
    }

    private void appendNutrition(StringBuilder text, NutritionDto nutrition) {
        text.append("Näring per portion:\n");
        appendNutritionRow(text, "Energi", nutrition.energyKcal(), "kcal");
        appendNutritionRow(text, "Protein", nutrition.proteinGrams(), "g");
        appendNutritionRow(text, "Kolhydrater", nutrition.carbohydrateGrams(), "g");
        appendNutritionRow(text, "Fett", nutrition.fatGrams(), "g");
        appendNutritionRow(text, "Salt", nutrition.saltGrams(), "g");
    }

    private void appendNutritionRow(
            StringBuilder text, String label, BigDecimal value, String unit) {
        if (value == null) {
            return;
        }

        text.append("- ")
                .append(label)
                .append(": ")
                .append(value.toPlainString())
                .append(" ")
                .append(unit)
                .append("\n");
    }
}

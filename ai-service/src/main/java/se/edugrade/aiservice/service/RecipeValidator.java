package se.edugrade.aiservice.service;

import org.springframework.stereotype.Component;
import se.edugrade.aiservice.dto.NutritionDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.dto.RecipeIngredientDto;

import java.math.BigDecimal;

/**
 * Kontrollerar att AI:ns recept innehåller allt som krävs innan det
 * berikas med pris och näring.
 */
@Component
public class RecipeValidator {

    public void validate(RecipeDto recipe) {
        if (recipe == null) {
            throw new RecipeValidationException("Recept saknas");
        }

        if (recipe.name() == null || recipe.name().isBlank()) {
            throw new RecipeValidationException("Receptet saknar namn");
        }

        if (recipe.portions() <= 0) {
            throw new RecipeValidationException("Antal portioner måste vara större än 0");
        }

        if (recipe.instructions() == null || recipe.instructions().isBlank()) {
            throw new RecipeValidationException("Receptet saknar instruktioner");
        }

        if (recipe.ingredients() == null || recipe.ingredients().isEmpty()) {
            throw new RecipeValidationException("Receptet saknar ingredienser");
        }

        for (RecipeIngredientDto ingredient : recipe.ingredients()) {
            validateIngredient(ingredient);
        }

        if (recipe.pricePerPortion() != null && recipe.pricePerPortion().signum() <= 0) {
            throw new RecipeValidationException("Pris per portion är ogiltigt");
        }

        if (recipe.nutritionPerPortion() == null) {
            throw new RecipeValidationException("Näringsvärden saknas");
        }

        validateNutrition(recipe.nutritionPerPortion());
    }

    private void validateIngredient(RecipeIngredientDto ingredient) {
        if (ingredient == null) {
            throw new RecipeValidationException("Receptet innehåller en tom ingrediens");
        }

        if (ingredient.articleNumber() == null || ingredient.articleNumber().isBlank()) {
            throw new RecipeValidationException("Ingrediens saknar artikelnummer");
        }

        if (!ingredient.articleNumber().matches("AVT-\\d{3,6}")) {
            throw new RecipeValidationException(
                    "Ogiltigt artikelnummer: " + ingredient.articleNumber());
        }

        if (ingredient.articleName() == null || ingredient.articleName().isBlank()) {
            throw new RecipeValidationException(
                    "Ingrediens " + ingredient.articleNumber() + " saknar artikelnamn");
        }

        if (ingredient.amount() == null || ingredient.amount().signum() <= 0) {
            throw new RecipeValidationException(
                    "Ingrediens " + ingredient.articleNumber() + " saknar giltig mängd");
        }

        if (ingredient.unit() == null || ingredient.unit().isBlank()) {
            throw new RecipeValidationException(
                    "Ingrediens " + ingredient.articleNumber() + " saknar enhet");
        }
    }

    private void validateNutrition(NutritionDto nutrition) {
        requireNonNegative(nutrition.energyKcal(), "energi");
        requireNonNegative(nutrition.proteinGrams(), "protein");
        requireNonNegative(nutrition.carbohydrateGrams(), "kolhydrater");
        requireNonNegative(nutrition.fatGrams(), "fett");
        requireNonNegative(nutrition.saltGrams(), "salt");
    }

    private void requireNonNegative(BigDecimal value, String field) {
        if (value == null || value.signum() < 0) {
            throw new RecipeValidationException("Näringsvärdet " + field + " saknas eller är ogiltigt");
        }
    }
}

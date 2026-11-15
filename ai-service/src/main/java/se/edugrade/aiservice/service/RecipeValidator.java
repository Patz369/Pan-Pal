package se.edugrade.aiservice.service;

import org.springframework.stereotype.Component;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.dto.RecipeIngredientDto;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Kontrollerar att AI:ns recept innehåller allt som krävs.
 *
 * Fälten och gränserna matchar SaveRecipeRequest i meal-planning-service,
 * så att ett recept som godkänns här också kan sparas där.
 * Näring, pris och kostnad valideras inte här.
 */
@Component
public class RecipeValidator {

    private static final int MAX_NAME_LENGTH = 255;
    private static final int MAX_INSTRUCTIONS_LENGTH = 5000;
    private static final int MAX_ARTICLE_NAME_LENGTH = 255;
    private static final int MAX_AMOUNT_INTEGER_DIGITS = 7;
    private static final int MAX_AMOUNT_FRACTION_DIGITS = 3;
    private static final Set<String> ALLOWED_UNITS = Set.of("kg", "L", "st");

    public void validate(RecipeDto recipe) {
        if (recipe == null) {
            throw new RecipeValidationException("Recept saknas");
        }

        if (recipe.name() == null || recipe.name().isBlank()) {
            throw new RecipeValidationException("Receptet saknar namn");
        }

        if (recipe.name().length() > MAX_NAME_LENGTH) {
            throw new RecipeValidationException(
                    "Receptets namn får vara högst " + MAX_NAME_LENGTH + " tecken");
        }

        if (recipe.portions() <= 0) {
            throw new RecipeValidationException("Antal portioner måste vara större än 0");
        }

        if (recipe.instructions() == null || recipe.instructions().isBlank()) {
            throw new RecipeValidationException("Receptet saknar instruktioner");
        }

        if (recipe.instructions().length() > MAX_INSTRUCTIONS_LENGTH) {
            throw new RecipeValidationException(
                    "Instruktionerna får vara högst " + MAX_INSTRUCTIONS_LENGTH + " tecken");
        }

        if (recipe.ingredients() == null || recipe.ingredients().isEmpty()) {
            throw new RecipeValidationException("Receptet saknar ingredienser");
        }

        for (RecipeIngredientDto ingredient : recipe.ingredients()) {
            validateIngredient(ingredient);
        }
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

        if (ingredient.articleName().length() > MAX_ARTICLE_NAME_LENGTH) {
            throw new RecipeValidationException(
                    "Artikelnamnet för " + ingredient.articleNumber()
                            + " får vara högst " + MAX_ARTICLE_NAME_LENGTH + " tecken");
        }

        if (ingredient.amount() == null || ingredient.amount().signum() <= 0) {
            throw new RecipeValidationException(
                    "Ingrediens " + ingredient.articleNumber() + " saknar giltig mängd");
        }

        if (!fitsDecimal(ingredient.amount(),
                MAX_AMOUNT_INTEGER_DIGITS, MAX_AMOUNT_FRACTION_DIGITS)) {
            throw new RecipeValidationException(
                    "Ingrediens " + ingredient.articleNumber()
                            + " har för många siffror i mängden");
        }

        if (ingredient.unit() == null || ingredient.unit().isBlank()) {
            throw new RecipeValidationException(
                    "Ingrediens " + ingredient.articleNumber() + " saknar enhet");
        }

        if (!ALLOWED_UNITS.contains(ingredient.unit())) {
            throw new RecipeValidationException(
                    "Ogiltig enhet för " + ingredient.articleNumber()
                            + ": " + ingredient.unit() + ". Använd kg, L eller st");
        }
    }

    private boolean fitsDecimal(BigDecimal value, int integerDigits, int fractionDigits) {
        BigDecimal normalized = value.stripTrailingZeros();
        return normalized.scale() <= fractionDigits
                && normalized.precision() - normalized.scale() <= integerDigits;
    }
}

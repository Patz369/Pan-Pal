package se.edugrade.aiservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.edugrade.aiservice.dto.NutritionDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.dto.RecipeIngredientDto;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecipeValidatorTest {

    private final RecipeValidator recipeValidator = new RecipeValidator();

    @Test
    @DisplayName("validate accepts a complete recipe")
    void validate_completeRecipe_doesNotThrow() {
        assertThatCode(() -> recipeValidator.validate(validRecipe()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("validate accepts a recipe without price because backend adds it later")
    void validate_recipeWithoutPrice_doesNotThrow() {
        assertThatCode(() -> recipeValidator.validate(new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                validRecipe().ingredients(),
                null,
                validRecipe().nutritionPerPortion()
        ))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("validate rejects a recipe without nutrition")
    void validate_missingNutrition_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                validRecipe().ingredients(),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Näringsvärden");
    }

    @Test
    @DisplayName("validate rejects a recipe without a name")
    void validate_missingName_throws() {
        RecipeDto recipe = new RecipeDto(
                " ",
                4,
                "1. Laga maten.",
                validRecipe().ingredients(),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("namn");
    }

    @Test
    @DisplayName("validate rejects a recipe without instructions")
    void validate_missingInstructions_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                " ",
                validRecipe().ingredients(),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("instruktioner");
    }

    @Test
    @DisplayName("validate rejects a recipe with zero portions")
    void validate_zeroPortions_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                0,
                "1. Laga maten.",
                validRecipe().ingredients(),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("portioner");
    }

    @Test
    @DisplayName("validate rejects a recipe without ingredients")
    void validate_noIngredients_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("ingredienser");
    }

    @Test
    @DisplayName("validate rejects an ingredient without article number")
    void validate_missingArticleNumber_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        " ", "Nötfärs", new BigDecimal("0.5"), "kg")),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("artikelnummer");
    }

    @Test
    @DisplayName("validate rejects an invalid article number format")
    void validate_invalidArticleNumber_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "Nötfärs", "Nötfärs", new BigDecimal("0.5"), "kg")),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Ogiltigt artikelnummer");
    }

    @Test
    @DisplayName("validate rejects an ingredient without article name")
    void validate_missingArticleName_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", " ", new BigDecimal("0.5"), "kg")),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("artikelnamn");
    }

    @Test
    @DisplayName("validate rejects an ingredient with zero amount")
    void validate_zeroAmount_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "Nötfärs", BigDecimal.ZERO, "kg")),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("mängd");
    }

    @Test
    @DisplayName("validate rejects an ingredient without unit")
    void validate_missingUnit_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "Nötfärs", new BigDecimal("0.5"), " ")),
                null,
                null
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("enhet");
    }

    @Test
    @DisplayName("validate rejects negative nutrition values")
    void validate_negativeNutrition_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                validRecipe().ingredients(),
                null,
                new NutritionDto(
                        new BigDecimal("450"),
                        new BigDecimal("-1"),
                        new BigDecimal("20"),
                        new BigDecimal("25"),
                        new BigDecimal("1.2")
                )
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("protein");
    }

    private RecipeDto validRecipe() {
        return new RecipeDto(
                "Köttfärssås",
                4,
                "1. Fräs löken. 2. Bryn färsen.",
                List.of(
                        new RecipeIngredientDto(
                                "AVT-0001", "Nötfärs 10 %, kyld",
                                new BigDecimal("0.5"), "kg"),
                        new RecipeIngredientDto(
                                "AVT-0099", "Gul lök",
                                new BigDecimal("0.2"), "kg")
                ),
                new BigDecimal("32.50"),
                new NutritionDto(
                        new BigDecimal("450"),
                        new BigDecimal("32"),
                        new BigDecimal("20"),
                        new BigDecimal("25"),
                        new BigDecimal("1.2")
                )
        );
    }
}

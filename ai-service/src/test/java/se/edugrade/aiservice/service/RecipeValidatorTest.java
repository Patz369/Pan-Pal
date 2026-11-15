package se.edugrade.aiservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
    @DisplayName("validate rejects a recipe without a name")
    void validate_missingName_throws() {
        RecipeDto recipe = new RecipeDto(
                " ",
                4,
                "1. Laga maten.",
                validRecipe().ingredients()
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
                validRecipe().ingredients()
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
                validRecipe().ingredients()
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
                List.of()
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
                        " ", "Nötfärs", new BigDecimal("0.5"), "kg"))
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
                        "Nötfärs", "Nötfärs", new BigDecimal("0.5"), "kg"))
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
                        "AVT-0001", " ", new BigDecimal("0.5"), "kg"))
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
                        "AVT-0001", "Nötfärs", BigDecimal.ZERO, "kg"))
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
                        "AVT-0001", "Nötfärs", new BigDecimal("0.5"), " "))
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("enhet");
    }

    @Test
    @DisplayName("validate rejects an unknown unit")
    void validate_unknownUnit_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "Nötfärs", new BigDecimal("0.5"), "dl"))
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Ogiltig enhet");
    }

    @Test
    @DisplayName("validate rejects a name longer than 255 characters")
    void validate_tooLongName_throws() {
        RecipeDto recipe = new RecipeDto(
                "a".repeat(256),
                4,
                "1. Laga maten.",
                validRecipe().ingredients()
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("namn");
    }

    @Test
    @DisplayName("validate rejects instructions longer than 5000 characters")
    void validate_tooLongInstructions_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "a".repeat(5001),
                validRecipe().ingredients()
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Instruktionerna");
    }

    @Test
    @DisplayName("validate rejects an article name longer than 255 characters")
    void validate_tooLongArticleName_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "a".repeat(256), new BigDecimal("0.5"), "kg"))
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Artikelnamnet");
    }

    @Test
    @DisplayName("validate rejects an amount with too many decimals")
    void validate_tooManyDecimals_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "Nötfärs", new BigDecimal("0.0001"), "kg"))
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("siffror");
    }

    @Test
    @DisplayName("validate rejects an amount with too many integer digits")
    void validate_tooManyIntegerDigits_throws() {
        RecipeDto recipe = new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "Nötfärs", new BigDecimal("12345678"), "kg"))
        );

        assertThatThrownBy(() -> recipeValidator.validate(recipe))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("siffror");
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
                )
        );
    }
}

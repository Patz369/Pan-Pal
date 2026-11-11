package se.edugrade.aiservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.edugrade.aiservice.dto.NutritionDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.dto.RecipeIngredientDto;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RecipeFormatterTest {

    private final RecipeFormatter recipeFormatter = new RecipeFormatter();

    @Test
    @DisplayName("format returns readable recipe text with instructions, price and nutrition")
    void format_returnsReadableText() {
        List<RecipeDto> recipes = List.of(new RecipeDto(
                "Köttfärssås",
                4,
                "1. Fräs löken. 2. Bryn färsen. 3. Låt sjuda.",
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
        ));

        String text = recipeFormatter.format(recipes);

        assertThat(text).contains("Köttfärssås (4 portioner)");
        assertThat(text).contains("Instruktioner:");
        assertThat(text).contains("1. Fräs löken. 2. Bryn färsen. 3. Låt sjuda.");
        assertThat(text).contains("- AVT-0001: Nötfärs 10 %, kyld, 0.5 kg");
        assertThat(text).contains("- AVT-0099: Gul lök, 0.2 kg");
        assertThat(text).contains("Pris per portion: 32.50 kr");
        assertThat(text).contains("Energi: 450 kcal");
        assertThat(text).contains("Protein: 32 g");
        assertThat(text).contains("Kolhydrater: 20 g");
        assertThat(text).contains("Fett: 25 g");
        assertThat(text).contains("Salt: 1.2 g");
    }

    @Test
    @DisplayName("format says when nutrition could not be calculated")
    void format_missingNutrition_returnsNote() {
        List<RecipeDto> recipes = List.of(new RecipeDto(
                "Köttfärssås",
                4,
                "1. Laga maten.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001", "Nötfärs", new BigDecimal("0.5"), "kg")),
                null,
                null
        ));

        String text = recipeFormatter.format(recipes);

        assertThat(text).contains("Näringsvärden: kunde inte beräknas.");
    }

    @Test
    @DisplayName("format returns a friendly message when there are no recipes")
    void format_empty_returnsFriendlyMessage() {
        assertThat(recipeFormatter.format(List.of()))
                .isEqualTo("Inga recept hittades.");
    }
}

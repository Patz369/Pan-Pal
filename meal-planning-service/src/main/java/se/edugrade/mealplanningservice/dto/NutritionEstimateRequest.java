package se.edugrade.mealplanningservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record NutritionEstimateRequest(
        @NotNull @Positive @Digits(integer = 10, fraction = 0) @Max(Integer.MAX_VALUE) BigDecimal portions,
        @NotEmpty List<@NotNull @Valid Ingredient> ingredients) {

    public record Ingredient(
            @NotBlank String articleNumber,
            @Size(max = 255) String articleName,
            @NotNull @PositiveOrZero @Digits(integer = 7, fraction = 3) BigDecimal amount,
            @NotNull @Pattern(regexp = "kg|L|st") String unit) {
    }
}

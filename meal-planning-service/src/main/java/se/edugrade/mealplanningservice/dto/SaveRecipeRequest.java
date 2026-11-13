package se.edugrade.mealplanningservice.dto;


import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class SaveRecipeRequest {

    @NotBlank
    @Size(max = 255)
    private String name;
    @Positive
    private int portions;
    @NotBlank
    @Size(max = 5000)
    private String instructions;
    @NotNull
    @Valid
    private List<@NotNull IngredientRequest> ingredients;

    @Data
    @NoArgsConstructor
    public static class IngredientRequest {
        @NotBlank
        private String articleNumber;
        @NotBlank
        private String articleName;
        @NotNull
        @DecimalMin("0")
        @Digits(integer = 7, fraction = 3)
        private BigDecimal amount;
        @NotBlank
        private String unit;
    }
}

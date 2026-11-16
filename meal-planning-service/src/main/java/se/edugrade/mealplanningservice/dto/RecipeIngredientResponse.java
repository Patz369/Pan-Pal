package se.edugrade.mealplanningservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RecipeIngredientResponse {
    private String articleNumber;
    private String articleName;
    private BigDecimal amount;
    private String unit;
    private BigDecimal cost;
}

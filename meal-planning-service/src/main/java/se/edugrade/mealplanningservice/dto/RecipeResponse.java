package se.edugrade.mealplanningservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class RecipeResponse {
    private Long id;
    private String name;
    private int portions;
    private String instructions;
    private BigDecimal totalCost;
    private BigDecimal costPerPortion;
    private List<RecipeIngredientResponse> ingredients;
}

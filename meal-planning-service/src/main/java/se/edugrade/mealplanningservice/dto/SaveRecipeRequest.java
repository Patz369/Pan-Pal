package se.edugrade.mealplanningservice.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class SaveRecipeRequest {

    private String name;
    private int portions;
    private String instructions;
    private List<IngredientRequest> ingredients = new ArrayList<>();

    @Data
    @NoArgsConstructor
    public static class IngredientRequest {
        private String articleNumber;
        private String articleName;
        private BigDecimal amount;
        private String unit;
        private BigDecimal packageSize;
        private BigDecimal packagePrice;
    }
}

package se.edugrade.mealplanningservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiRecipeResponse(String name, int portions, List<Ingredient> ingredients) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ingredient(String articleNumber, BigDecimal amount) {

    }
}

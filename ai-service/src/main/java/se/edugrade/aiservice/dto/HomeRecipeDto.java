package se.edugrade.aiservice.dto;

import java.math.BigDecimal;
import java.util.List;

public record HomeRecipeDto(
        String name,
        int portions,
        String instructions,
        List<Ingredient> ingredients
) {
    public record Ingredient(String name, BigDecimal amount, String unit, Source source) {
    }

    public enum Source {
        AT_HOME,
        REQUIRED_EXTRA,
        OPTIONAL_EXTRA
    }
}

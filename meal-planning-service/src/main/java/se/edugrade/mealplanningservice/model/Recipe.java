package se.edugrade.mealplanningservice.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Getter
public class Recipe {

    private final String name;
    private final int portions;
    private final List<RecipeIngredient> ingredients;

    public Recipe(String name, int portions, List<RecipeIngredient> ingredients) {
        this.name = Objects.requireNonNull(name, "Receptnamn saknas");
        this.ingredients = List.copyOf(Objects.requireNonNull(ingredients, "Ingredienslistan saknas"));

        if (portions <= 0) {
            throw new IllegalArgumentException("Antal portioner måste vara större än 0");
        }
        this.portions = portions;
    }

    public BigDecimal totalCost() {
        return ingredients.stream()
                .map(RecipeIngredient::cost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal costPerPortion() {
        return totalCost().divide(BigDecimal.valueOf(portions), 2, RoundingMode.HALF_UP);
    }
}

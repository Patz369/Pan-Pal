package se.edugrade.mealplanningservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.ObjectStreamClass;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int portions;

    @Column(nullable = false, length = 5000)
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecipeStatus status = RecipeStatus.GENERATED;

    private String createdBy;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    public Recipe(String name, int portions, String instructions, List<RecipeIngredient> ingredients) {
        this.name = Objects.requireNonNull(name, "Receptnamn saknas");
        this.instructions = Objects.requireNonNull(instructions, "Tillagningsinstruktioner saknas");
        Objects.requireNonNull(ingredients, "Ingredienslistan saknas");

        if (portions <= 0) {
            throw new IllegalArgumentException("Antal portioner måste vara större än 0");
        }
        this.portions = portions;
        ingredients.forEach(this::addIngredient);
    }

    public void replaceIngredients(List<RecipeIngredient> newIngredients) {
        Objects.requireNonNull(newIngredients, "Ingredienslistan saknas");
        ingredients.clear();
        newIngredients.forEach(this::addIngredient);
    }

    private void addIngredient(RecipeIngredient ingredient) {
        ingredient.setRecipe(this);
        this.ingredients.add(ingredient);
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

package se.edugrade.mealplanningservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.edugrade.mealplanningservice.dto.SaveRecipeRequest;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeIngredient;
import se.edugrade.mealplanningservice.service.RecipeService;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void saveRecipe(@RequestBody SaveRecipeRequest request) {
        List<RecipeIngredient> ingredients = request.getIngredients().stream()
                .map(ingredient -> new RecipeIngredient(
                        ingredient.getArticleNumber(),
                        ingredient.getArticleName(),
                        ingredient.getAmount(),
                        ingredient.getUnit(),
                        ingredient.getPackageSize(),
                        ingredient.getPackagePrice()
                ))
                .toList();

        Recipe recipe = new Recipe(
                request.getName(),
                request.getPortions(),
                request.getInstructions(),
                ingredients
        );

        recipeService.saveRecipe(recipe);
    }
}

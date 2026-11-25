package se.edugrade.mealplanningservice.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import se.edugrade.mealplanningservice.dto.NutritionEstimateRequest;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse;
import se.edugrade.mealplanningservice.service.RecipeNutritionService;

@RestController
public class RecipeNutritionController {
    private final RecipeNutritionService recipeNutritionService;

    public RecipeNutritionController(RecipeNutritionService recipeNutritionService) {
        this.recipeNutritionService = recipeNutritionService;
    }

    @PostMapping("/api/recipes/nutrition-estimate")
    public NutritionEstimateResponse estimate(@Valid @RequestBody NutritionEstimateRequest request) {
        return recipeNutritionService.estimate(request);
    }
}

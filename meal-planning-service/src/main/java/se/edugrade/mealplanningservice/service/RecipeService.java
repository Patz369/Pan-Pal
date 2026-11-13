package se.edugrade.mealplanningservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeStatus;
import se.edugrade.mealplanningservice.repository.RecipeRepository;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Transactional
    public Recipe saveRecipe(Recipe recipe) {
        recipe.setStatus(RecipeStatus.SAVED);
        return recipeRepository.save(recipe);
    }
}

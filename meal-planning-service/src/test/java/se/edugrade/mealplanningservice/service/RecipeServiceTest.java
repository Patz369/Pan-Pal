package se.edugrade.mealplanningservice.service;

import org.junit.jupiter.api.Test;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeIngredient;
import se.edugrade.mealplanningservice.model.RecipeStatus;
import se.edugrade.mealplanningservice.repository.RecipeRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RecipeServiceTest {

    @Test
    void saveRecipe_setsStatusToSavedAndSavesRecipe() {
        RecipeRepository recipeRepository = mock(RecipeRepository.class);
        RecipeService recipeService = new RecipeService(recipeRepository);

        Recipe recipe = new Recipe(
                "Kycklinggryta",
                4,
                "Bryn kycklingen och låt den puttra i grytan.",
                List.of(new RecipeIngredient(
                        "AVT-0001",
                        "Kycklingfilé",
                        new BigDecimal("0.5"),
                        "kg",
                        new BigDecimal("2.5"),
                        new BigDecimal("200.00")
                ))
        );

        when(recipeRepository.save(recipe)).thenReturn(recipe);

        Recipe savedRecipe = recipeService.saveRecipe(recipe);

        assertThat(savedRecipe.getStatus()).isEqualTo(RecipeStatus.SAVED);
        verify(recipeRepository).save(recipe);
    }
}

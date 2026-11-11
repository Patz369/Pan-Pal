package se.edugrade.mealplanningservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.edugrade.mealplanningservice.model.Recipe;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
}

package se.edugrade.mealplanningservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeStatus;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByStatusAndCreatedBy(RecipeStatus status, String createdBy);
    List<Recipe> findByStatusAndCreatedByAndNameContainingIgnoreCase(RecipeStatus status, String createdBy, String name);
}

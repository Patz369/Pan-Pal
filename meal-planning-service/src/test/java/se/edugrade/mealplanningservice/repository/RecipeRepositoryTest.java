package se.edugrade.mealplanningservice.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeIngredient;
import se.edugrade.mealplanningservice.model.RecipeStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RecipeRepositoryTest {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Ett sparat recept kan hämtas med sina ingredienser")
    void save_andFindById_returnsRecipeWithIngredients() {
        var recipe = new Recipe("Köttfärssås", 8, "Bryn färsen och låt såsen puttra.", List.of(createNotfars(), createKyckling()));
        var savedId = recipeRepository.save(recipe).getId();
        entityManager.flush();
        entityManager.clear();

        var found = recipeRepository.findById(savedId).orElseThrow();

        assertThat(found.getName()).isEqualTo("Köttfärssås");
        assertThat(found.getPortions()).isEqualTo(8);
        assertThat(found.getIngredients()).hasSize(2);
        assertThat(found.totalCost()).isEqualByComparingTo("370.40");
    }

    @Test
    @DisplayName("Ingredienserna tas bort när receptet tas bort")
    void delete_removesIngriedients() {
        var savedId = recipeRepository.save(
                new Recipe("Köttfärssås", 8, "Bryn färsen och låt såsen puttra.", List.of(createNotfars()))).getId();
        entityManager.flush();
        entityManager.clear();

        recipeRepository.deleteById(savedId);
        entityManager.flush();

        var ingredientCount = entityManager.getEntityManager()
                .createQuery("SELECT COUNT(i) FROM RecipeIngredient i", Long.class)
                .getSingleResult();
        assertThat(ingredientCount).isZero();
    }

    @Test
    @DisplayName("Bara sparade recept hämtas")
    void findByStatus_returnsOnlySavedRecipes() {
        var saved = new Recipe("Köttfärssås", 8, "Bryn färsen och låt såsen puttra.", List.of(createNotfars()));
        saved.setStatus(RecipeStatus.SAVED);
        entityManager.persist(saved);
        entityManager.persist(new Recipe("Kycklinggryta", 4, "Stek kycklingen.", List.of(createKyckling())));
        entityManager.flush();
        entityManager.clear();

        var found = recipeRepository.findByStatus(RecipeStatus.SAVED);

        assertThat(found).hasSize(1);
        assertThat(found.getFirst().getName()).isEqualTo("Köttfärssås");
    }

    @Test
    @DisplayName("Tom lista när inga recept är sparade")
    void findByStatus_noSavedRecipes_returnsEmptyList() {
        entityManager.persist(new Recipe("Kycklinggryta", 4, "Stek kycklingen.", List.of(createKyckling())));
        entityManager.flush();
        entityManager.clear();

        var found = recipeRepository.findByStatus(RecipeStatus.SAVED);

        assertThat(found).isEmpty();
    }

    private RecipeIngredient createNotfars() {
        return new RecipeIngredient("AVT-0001", "Nötfärs 10 %, kyld",
                new BigDecimal("2.5"), "kg", new BigDecimal("10"), new BigDecimal("1040.00"));
    }

    private RecipeIngredient createKyckling() {
        return new RecipeIngredient("AVT-0013", "Kycklingbröstfilé, kyld",
                new BigDecimal("1.2"), "kg", new BigDecimal("10"), new BigDecimal("920"));
    }
}

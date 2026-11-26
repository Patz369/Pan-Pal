package se.edugrade.mealplanningservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import se.edugrade.mealplanningservice.client.ProductServiceClient;
import se.edugrade.mealplanningservice.dto.ProductDto;
import se.edugrade.mealplanningservice.dto.SaveRecipeRequest;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeIngredient;
import se.edugrade.mealplanningservice.model.RecipeStatus;
import se.edugrade.mealplanningservice.repository.RecipeRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecipeServiceTest {
    private final RecipeRepository repository = mock(RecipeRepository.class);
    private final ProductServiceClient client = mock(ProductServiceClient.class);
    private final RecipeService service = new RecipeService(repository, client);
    private final ProductDto product = new ProductDto("AVT-0001", "Katalogens namn", "kg",
            new BigDecimal("10"), new BigDecimal("1040.00"));

    private SaveRecipeRequest request(String articleNumber, String unit) {
        var ingredient = new SaveRecipeRequest.IngredientRequest();
        ingredient.setArticleNumber(articleNumber);
        ingredient.setArticleName("AI-namn som inte ska sparas");
        ingredient.setAmount(new BigDecimal("0.5"));
        ingredient.setUnit(unit);
        var request = new SaveRecipeRequest();
        request.setName("Gryta");
        request.setPortions(4);
        request.setInstructions("Bryn färsen.");
        request.setIngredients(List.of(ingredient));
        return request;
    }

    @Test
    void savesCatalogSnapshotAndStatusWithOneLookupForMultipleIngredients() {
        when(client.fetchProducts()).thenReturn(List.of(product));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var request = request("AVT-0001", "kg");
        request.setIngredients(List.of(request.getIngredients().getFirst(), request.getIngredients().getFirst()));
        Recipe saved = service.saveRecipe(request, "Anna");
        assertThat(saved.getStatus()).isEqualTo(RecipeStatus.SAVED);
        assertThat(saved.getCreatedBy()).isEqualTo("Anna");
        assertThat(saved.getName()).isEqualTo(request.getName());
        assertThat(saved.getInstructions()).isEqualTo(request.getInstructions());
        assertThat(saved.getPortions()).isEqualTo(4);
        assertThat(saved.getIngredients()).hasSize(2).allSatisfy(ingredient -> {
            assertThat(ingredient.getArticleName()).isEqualTo("Katalogens namn");
            assertThat(ingredient.getArticleNumber()).isEqualTo("AVT-0001");
            assertThat(ingredient.getAmount()).isEqualByComparingTo("0.5");
            assertThat(ingredient.getUnit()).isEqualTo("kg");
            assertThat(ingredient.getPackageSize()).isEqualByComparingTo("10");
            assertThat(ingredient.getPackagePrice()).isEqualByComparingTo("1040");
            assertThat(ingredient.getRecipe()).isSameAs(saved);
        });
        assertThat(saved.totalCost()).isEqualByComparingTo("104.00");
        verify(client, times(1)).fetchProducts();
        verify(repository).save(saved);
    }

    @Test
    void unknownSecondArticleRejectsWholeRecipe() {
        when(client.fetchProducts()).thenReturn(List.of(product));
        var request = request("AVT-0001", "kg");
        request.setIngredients(List.of(request.getIngredients().getFirst(), request("UNKNOWN", "kg").getIngredients().getFirst()));
        assertThatThrownBy(() -> service.saveRecipe(request, "Anna")).isInstanceOfSatisfying(RecipeSaveException.class,
                error -> assertThat(error.getCode()).isEqualTo("UNKNOWN_ARTICLE"));
        verifyNoInteractions(repository);
    }

    @Test
    void mismatchedUnitRejectsWholeRecipe() {
        when(client.fetchProducts()).thenReturn(List.of(product));
        assertThatThrownBy(() -> service.saveRecipe(request("AVT-0001", "L"), "Anna"))
                .isInstanceOfSatisfying(RecipeSaveException.class,
                        error -> assertThat(error.getCode()).isEqualTo("UNIT_MISMATCH"));
        verifyNoInteractions(repository);
    }

    @Test
    void unavailableProductServiceDoesNotSave() {
        var failure = new RecipeSaveException(HttpStatus.SERVICE_UNAVAILABLE, "PRODUCT_SERVICE_UNAVAILABLE", "Kunde inte nå product-service.");
        when(client.fetchProducts()).thenThrow(failure);
        assertThatThrownBy(() -> service.saveRecipe(request("AVT-0001", "kg"), "Anna")).isSameAs(failure);
        verifyNoInteractions(repository);
    }

    @Test
    void duplicateCatalogArticlesAreRejected() {
        when(client.fetchProducts()).thenReturn(List.of(product, product));
        assertThatThrownBy(() -> service.saveRecipe(request("AVT-0001", "kg"), "Anna"))
                .isInstanceOfSatisfying(RecipeSaveException.class,
                        error -> assertThat(error.getCode()).isEqualTo("INVALID_PRODUCT_DATA"));
        verifyNoInteractions(repository);
    }

    @Test
    void missingPriceAndInvalidPackageSizeAreRejected() {
        for (ProductDto invalid : List.of(
                new ProductDto("AVT-0001", "Namn", "kg", BigDecimal.TEN, null),
                new ProductDto("AVT-0001", "Namn", "kg", BigDecimal.ZERO, BigDecimal.TEN))) {
            when(client.fetchProducts()).thenReturn(List.of(invalid));
            assertThatThrownBy(() -> service.saveRecipe(request("AVT-0001", "kg"), "Anna"))
                    .isInstanceOfSatisfying(RecipeSaveException.class,
                            error -> assertThat(error.getCode()).isEqualTo("INVALID_PRODUCT_DATA"));
        }
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Hämtar sparade recept med kostnad")
    void getSavedRecipes_returnsRecipesWithStatusSaved() {
        var ingredient = new RecipeIngredient("AVT-0001", "Nötfärs", new BigDecimal("0.5"), "kg", new BigDecimal("10"), new BigDecimal("1040.00"));
        var recipe = new Recipe("Gryta", 4, "Bryn färsen.", List.of(ingredient));
        recipe.setStatus(RecipeStatus.SAVED);
        when(repository.findByStatusAndCreatedBy(RecipeStatus.SAVED, "Anna")).thenReturn(List.of(recipe));

        var result = service.getSavedRecipes("Anna");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getName()).isEqualTo("Gryta");
        assertThat(result.getFirst().getTotalCost()).isEqualByComparingTo("52.00"); // 1040 kr per 10 kg × 0,5 kg = 52,00 kr
        assertThat(result.getFirst().getIngredients()).hasSize(1);
    }

    @Test
    @DisplayName("Sökning skickar söktexten utan mellanslag till repository")
    void searchSavedRecipes_trimsSearchText() {
        var recipe = new Recipe("Kycklinggryta", 4, "Stek kycklingen.", List.of());
        recipe.setStatus(RecipeStatus.SAVED);
        when(repository.findByStatusAndCreatedByAndNameContainingIgnoreCase(RecipeStatus.SAVED, "Anna", "gryta"))
                .thenReturn(List.of(recipe));

        var result = service.searchSavedRecipes("Anna", "  gryta  ");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getName()).isEqualTo("Kycklinggryta");
    }

    @Test
    @DisplayName("Tom sökning returnerar alla sparade recept")
    void searchSavedRecipes_blankSearch_returnsAllSavedRecipes() {
        var recipe = new Recipe("Kycklinggryta", 4, "Stek kycklingen.", List.of());
        recipe.setStatus(RecipeStatus.SAVED);
        when(repository.findByStatusAndCreatedBy(RecipeStatus.SAVED, "Anna")).thenReturn(List.of(recipe));

        var result = service.searchSavedRecipes("Anna", "   ");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Ägaren kan ta bort sitt sparade recept")
    void deleteSavedRecipe_deletesOwnRecipe() {
        var recipe = new Recipe("Kycklinggryta", 4, "Stek kycklingen.", List.of());
        when(repository.findByIdAndCreatedBy(42L, "Anna")).thenReturn(Optional.of(recipe));

        service.deleteSavedRecipe(42L, "Anna");

        verify(repository).delete(recipe);
    }

    @Test
    @DisplayName("Ett recept som saknas eller tillhör någon annan tas inte bort")
    void deleteSavedRecipe_doesNotDeleteSomeoneElsesRecipe() {
        when(repository.findByIdAndCreatedBy(42L, "Anna")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteSavedRecipe(42L, "Anna"))
                .isInstanceOf(RecipeSaveException.class)
                .satisfies(error -> assertThat(((RecipeSaveException) error).getCode()).isEqualTo("RECIPE_NOT_FOUND"));
        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("Ägaren kan ändra sitt sparade recept")
    void updateRecipe_existingRecipe_updatesAllFields() {
        var recipe = new Recipe("Gryta", 4, "Bryn färsen.", List.of());
        var request = request("AVT-0001", "kg");
        request.setName("Ny gryta");
        request.setPortions(8);
        when(repository.findByIdAndCreatedBy(42L, "Anna")).thenReturn(Optional.of(recipe));
        when(client.fetchProducts()).thenReturn(List.of(product));
        when(repository.save(any())).thenReturn(recipe);

        service.updateRecipe(42L, request, "Anna");

        verify(repository).save(recipe);
        assertThat(recipe.getName()).isEqualTo("Ny gryta");
        assertThat(recipe.getPortions()).isEqualTo(8);
        assertThat(recipe.getIngredients()).hasSize(1);
    }

    @Test
    @DisplayName("Ett recept som saknas eller tillhör någon annan ändras inte")
    void updateRecipe_notFound_throwsException() {
        when(repository.findByIdAndCreatedBy(42L, "Anna")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateRecipe(42L, request("AVT-0001", "kg"), "Anna"))
                .isInstanceOf(RecipeSaveException.class);
        verify(repository, never()).save(any());
    }
}

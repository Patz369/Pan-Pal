package se.edugrade.mealplanningservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.edugrade.mealplanningservice.dto.RecipeIngredientResponse;
import se.edugrade.mealplanningservice.dto.RecipeResponse;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeStatus;
import se.edugrade.mealplanningservice.repository.RecipeRepository;
import se.edugrade.mealplanningservice.client.ProductServiceClient;
import se.edugrade.mealplanningservice.dto.ProductDto;
import se.edugrade.mealplanningservice.dto.SaveRecipeRequest;
import se.edugrade.mealplanningservice.model.RecipeIngredient;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final ProductServiceClient productServiceClient;

    public RecipeService(RecipeRepository recipeRepository, ProductServiceClient productServiceClient) {
        this.recipeRepository = recipeRepository;
        this.productServiceClient = productServiceClient;
    }

    @Transactional
    public Recipe saveRecipe(SaveRecipeRequest request, String createdBy) {
        Map<String, ProductDto> products = new HashMap<>();
        for (ProductDto product : productServiceClient.fetchProducts()) {
            if (product == null || product.articleNumber() == null || product.articleNumber().isBlank()
                    || products.putIfAbsent(product.articleNumber(), product) != null) {
                throw invalidProduct("Avtalslistan innehåller saknade eller dubbla artikelnummer.");
            }
        }
        // Verifiera hela receptet innan något lämnas till repository.
        List<RecipeIngredient> ingredients = request.getIngredients().stream().map(ingredient -> {
            ProductDto product = products.get(ingredient.getArticleNumber());
            if (product == null) {
                throw new RecipeSaveException(HttpStatus.UNPROCESSABLE_ENTITY, "UNKNOWN_ARTICLE",
                        "Artikel " + ingredient.getArticleNumber() + " saknas i avtalslistan. Receptet har inte sparats.");
            }
            String unit = switch (product.unitType() == null ? "" : product.unitType()) {
                case "KILOGRAM" -> "kg";
                case "LITER" -> "L";
                case "STYCK" -> "st";
                default -> throw invalidProduct("Okänd enhet för artikel " + product.articleNumber() + ".");
            };
            if (!unit.equals(ingredient.getUnit())) {
                throw new RecipeSaveException(HttpStatus.UNPROCESSABLE_ENTITY, "UNIT_MISMATCH",
                        "Artikel " + product.articleNumber() + " kräver enheten " + unit
                                + ". Receptet har inte sparats.");
            }
            if (product.articleName() == null || product.articleName().isBlank() || product.articleName().length() > 255
                    || !fitsDecimal(product.unitQuantity(), 7, 3) || product.unitQuantity().signum() <= 0
                    || !fitsDecimal(product.priceSEK(), 8, 2) || product.priceSEK().signum() < 0) {
                throw invalidProduct("Ogiltigt namn, förpackningsstorlek eller pris för artikel " + product.articleNumber() + ".");
            }
            return new RecipeIngredient(product.articleNumber(), product.articleName(), ingredient.getAmount(),
                    unit, product.unitQuantity(), product.priceSEK());
        }).toList();
        Recipe recipe = new Recipe(request.getName(), request.getPortions(), request.getInstructions(), ingredients);
        recipe.setStatus(RecipeStatus.SAVED);
        recipe.setCreatedBy(createdBy);
        return recipeRepository.save(recipe);
    }

    public List<RecipeResponse> getSavedRecipes(String createdBy) {
        return recipeRepository.findByStatusAndCreatedBy(RecipeStatus.SAVED, createdBy).stream()
                .map(this::toRecipeResponse).toList();
    }

    public List<RecipeResponse> searchSavedRecipes(String createdBy, String search) {
        if (search == null || search.isBlank()) {
            return getSavedRecipes(createdBy);
        }
        return recipeRepository.findByStatusAndCreatedByAndNameContainingIgnoreCase(RecipeStatus.SAVED, createdBy, search.trim()).stream()
                .map(this::toRecipeResponse).toList();
    }

    private static boolean fitsDecimal(BigDecimal value, int integerDigits, int fractionDigits) {
        if (value == null) return false;
        BigDecimal normalized = value.stripTrailingZeros();
        return normalized.scale() <= fractionDigits && normalized.precision() - normalized.scale() <= integerDigits;
    }

    private static RecipeSaveException invalidProduct(String detail) {
        return new RecipeSaveException(HttpStatus.BAD_GATEWAY, "INVALID_PRODUCT_DATA",
                detail + " Receptet har inte sparats.");
    }

    private RecipeResponse toRecipeResponse(Recipe recipe) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getPortions(),
                recipe.getInstructions(),
                recipe.totalCost(),
                recipe.costPerPortion(),
                recipe.getIngredients().stream().map(this::toIngredientResponse).toList()
        );
    }

    private RecipeIngredientResponse toIngredientResponse(RecipeIngredient ingredient) {
        return new RecipeIngredientResponse(
                ingredient.getArticleNumber(),
                ingredient.getArticleName(),
                ingredient.getAmount(),
                ingredient.getUnit(),
                ingredient.cost()
        );
    }
}

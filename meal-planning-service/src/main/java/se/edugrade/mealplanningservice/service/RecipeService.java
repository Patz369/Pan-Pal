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
import java.util.Set;

@Service
public class RecipeService {

    // Enheterna i produktkontraktet: "kg", "L" eller "st"
    private static final Set<String> SUPPORTED_UNITS = Set.of("kg", "L", "st");

    private final RecipeRepository recipeRepository;
    private final ProductServiceClient productServiceClient;

    public RecipeService(RecipeRepository recipeRepository, ProductServiceClient productServiceClient) {
        this.recipeRepository = recipeRepository;
        this.productServiceClient = productServiceClient;
    }

    @Transactional
    public Recipe saveRecipe(SaveRecipeRequest request, String createdBy) {
        Map<String, ProductDto> catalog = fetchCatalog();
        // Verifiera hela receptet innan något lämnas till repository.
        List<RecipeIngredient> ingredients = request.getIngredients().stream()
                .map(ingredient -> toRecipeIngredient(ingredient, catalog))
                .toList();
        Recipe recipe = new Recipe(request.getName(), request.getPortions(), request.getInstructions(), ingredients);
        recipe.setStatus(RecipeStatus.SAVED);
        recipe.setCreatedBy(createdBy);
        return recipeRepository.save(recipe);
    }

    // Avtalslistan som uppslagstabell på artikelnummer
    private Map<String, ProductDto> fetchCatalog() {
        Map<String, ProductDto> catalog = new HashMap<>();
        for (ProductDto product : productServiceClient.fetchProducts()) {
            if (product == null || isBlank(product.articleNumber())
                    || catalog.putIfAbsent(product.articleNumber(), product) != null) {
                throw invalidProduct("Avtalslistan innehåller saknade eller dubbla artikelnummer.");
            }
        }
        return catalog;
    }

    // Namn, enhet och pris hämtas från avtalslistan, aldrig från det klienten skickade
    private RecipeIngredient toRecipeIngredient(SaveRecipeRequest.IngredientRequest ingredient,
                                                Map<String, ProductDto> catalog) {
        ProductDto product = findProduct(ingredient.getArticleNumber(), catalog);
        requireSupportedUnit(product);
        requireMatchingUnit(product, ingredient.getUnit());
        requireValidProductData(product);
        return new RecipeIngredient(product.articleNumber(), product.articleName(), ingredient.getAmount(),
                product.unit(), product.unitQuantity(), product.priceSEK());
    }

    private static ProductDto findProduct(String articleNumber, Map<String, ProductDto> catalog) {
        ProductDto product = catalog.get(articleNumber);
        if (product == null) {
            throw new RecipeSaveException(HttpStatus.UNPROCESSABLE_ENTITY, "UNKNOWN_ARTICLE",
                    "Artikel " + articleNumber + " saknas i avtalslistan. Receptet har inte sparats.");
        }
        return product;
    }

    private static void requireSupportedUnit(ProductDto product) {
        // null kontrolleras först: Set.of(...).contains(null) kastar NullPointerException
        if (product.unit() == null || !SUPPORTED_UNITS.contains(product.unit())) {
            throw invalidProduct("Okänd enhet för artikel " + product.articleNumber() + ".");
        }
    }

    private static void requireMatchingUnit(ProductDto product, String requestedUnit) {
        if (!product.unit().equals(requestedUnit)) {
            throw new RecipeSaveException(HttpStatus.UNPROCESSABLE_ENTITY, "UNIT_MISMATCH",
                    "Artikel " + product.articleNumber() + " kräver enheten " + product.unit()
                            + ". Receptet har inte sparats.");
        }
    }

    private static void requireValidProductData(ProductDto product) {
        boolean validName = !isBlank(product.articleName()) && product.articleName().length() <= 255;
        boolean validPackage = fitsDecimal(product.unitQuantity(), 7, 3) && product.unitQuantity().signum() > 0;
        boolean validPrice = fitsDecimal(product.priceSEK(), 8, 2) && product.priceSEK().signum() >= 0;
        if (!validName || !validPackage || !validPrice) {
            throw invalidProduct("Ogiltigt namn, förpackningsstorlek eller pris för artikel "
                    + product.articleNumber() + ".");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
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

    public void deleteSavedRecipe(Long id, String createdBy) {
        Recipe recipe = recipeRepository.findByIdAndCreatedBy(id, createdBy)
                .orElseThrow(() -> new RecipeSaveException(HttpStatus.NOT_FOUND, "RECIPE_NOT_FOUND", "Recept finns ej"));
        recipeRepository.delete(recipe);
    }

    @Transactional
    public RecipeResponse updateRecipe(Long id, SaveRecipeRequest request, String createdBy) {
        Recipe recipe = recipeRepository.findByIdAndCreatedBy(id, createdBy)
                .orElseThrow(() -> new RecipeSaveException(HttpStatus.NOT_FOUND, "RECIPE_NOT_FOUND", "Recept finns ej"));

        // Kontrollera alla ingredienser mot avtalslistan innan recepetet ändras
        Map<String, ProductDto> catalog = fetchCatalog();
        List<RecipeIngredient> ingredients = request.getIngredients().stream()
                .map(ingredient -> toRecipeIngredient(ingredient, catalog))
                .toList();

        recipe.setName(request.getName());
        recipe.setPortions(request.getPortions());
        recipe.setInstructions(request.getInstructions());
        recipe.replaceIngredients(ingredients);

        return toRecipeResponse(recipeRepository.save(recipe));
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

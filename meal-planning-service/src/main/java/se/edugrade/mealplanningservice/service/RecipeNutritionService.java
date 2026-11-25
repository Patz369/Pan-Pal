package se.edugrade.mealplanningservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import se.edugrade.mealplanningservice.client.ProductServiceClient;
import se.edugrade.mealplanningservice.dto.NutritionEstimateRequest;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse.IngredientIssue;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse.Nutrient;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse.PerPortion;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse.Reason;
import se.edugrade.mealplanningservice.dto.NutritionEstimateResponse.Status;
import se.edugrade.mealplanningservice.dto.ProductDto;
import se.edugrade.mealplanningservice.dto.ProductDto.NutritionEstimate;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
public class RecipeNutritionService {
    private static final List<String> ALL_NUTRIENTS = List.of("energyKcal", "proteinG", "carbohydratesG", "fatG");

    private final ProductServiceClient productServiceClient;

    public RecipeNutritionService(ProductServiceClient productServiceClient) {
        this.productServiceClient = productServiceClient;
    }

    public NutritionEstimateResponse estimate(NutritionEstimateRequest request) {
        Map<String, ProductDto> catalog = fetchCatalog();
        List<Contribution> contributions = new ArrayList<>();
        List<IngredientIssue> issues = new ArrayList<>();
        int expectedContributions = 0;

        for (int index = 0; index < request.ingredients().size(); index++) {
            var ingredient = request.ingredients().get(index);
            // Äldre sparade recept kan innehålla en rad som inte används.
            if (ingredient.amount().signum() == 0) continue;
            expectedContributions++;
            ProductDto product = catalog.get(ingredient.articleNumber());
            Reason issue = ingredientIssue(ingredient, product);
            if (issue != null) {
                issues.add(new IngredientIssue(index + 1, ingredient.articleNumber(), issue, ALL_NUTRIENTS));
                continue;
            }

            NutritionEstimate estimate = product.nutritionEstimate();
            contributions.add(new Contribution(amountInReferenceUnits(ingredient), estimate));
            List<String> missing = missingNutrients(estimate);
            if (!missing.isEmpty()) {
                issues.add(new IngredientIssue(index + 1, ingredient.articleNumber(), Reason.MISSING_NUTRIENT_VALUES, missing));
            }
        }

        var perPortion = new PerPortion(
                calculate(contributions, expectedContributions, request.portions(), NutritionEstimate::energyKcal, 0),
                calculate(contributions, expectedContributions, request.portions(), NutritionEstimate::proteinG, 1),
                calculate(contributions, expectedContributions, request.portions(), NutritionEstimate::carbohydratesG, 1),
                calculate(contributions, expectedContributions, request.portions(), NutritionEstimate::fatG, 1));
        boolean hasValues = perPortion.energyKcal().value() != null || perPortion.proteinG().value() != null
                || perPortion.carbohydratesG().value() != null || perPortion.fatG().value() != null;
        Status status = !hasValues ? Status.UNAVAILABLE : issues.isEmpty() ? Status.COMPLETE : Status.PARTIAL;
        return new NutritionEstimateResponse(status, perPortion, List.copyOf(issues));
    }

    private Map<String, ProductDto> fetchCatalog() {
        Map<String, ProductDto> catalog = new HashMap<>();
        for (ProductDto product : productServiceClient.fetchProducts()) {
            if (product == null || product.articleNumber() == null || product.articleNumber().isBlank()
                    || catalog.putIfAbsent(product.articleNumber(), product) != null) {
                throw new RecipeSaveException(HttpStatus.BAD_GATEWAY, "INVALID_PRODUCT_DATA",
                        "Avtalslistan innehåller saknade eller dubbla artikelnummer.");
            }
        }
        return catalog;
    }

    private static Reason ingredientIssue(NutritionEstimateRequest.Ingredient ingredient, ProductDto product) {
        if (product == null) return Reason.UNKNOWN_ARTICLE;
        if (ingredient.articleName() != null && !ingredient.articleName().equals(product.articleName())) {
            return Reason.ARTICLE_NAME_MISMATCH;
        }
        if (!ingredient.unit().equals(product.unit())) return Reason.UNIT_MISMATCH;
        if (product.nutritionEstimate() == null) return Reason.MISSING_NUTRITION_ESTIMATE;

        String expectedBasis = switch (ingredient.unit()) {
            case "kg" -> "per_100_g";
            case "L" -> "per_100_ml";
            case "st" -> "per_piece";
            default -> throw new IllegalArgumentException("Okänd receptenhet.");
        };
        return expectedBasis.equals(product.nutritionEstimate().basis()) ? null : Reason.INCOMPATIBLE_BASIS;
    }

    private static BigDecimal amountInReferenceUnits(NutritionEstimateRequest.Ingredient ingredient) {
        // Ett kg eller en liter innehåller tio referensmängder om 100 g respektive 100 ml.
        return ingredient.unit().equals("st") ? ingredient.amount() : ingredient.amount().movePointRight(1);
    }

    private static List<String> missingNutrients(NutritionEstimate estimate) {
        List<String> missing = new ArrayList<>();
        if (!usable(estimate.energyKcal())) missing.add("energyKcal");
        if (!usable(estimate.proteinG())) missing.add("proteinG");
        if (!usable(estimate.carbohydratesG())) missing.add("carbohydratesG");
        if (!usable(estimate.fatG())) missing.add("fatG");
        return missing;
    }

    private static Nutrient calculate(List<Contribution> contributions, int expectedContributions, BigDecimal portions,
                                      Function<NutritionEstimate, BigDecimal> readValue, int decimals) {
        BigDecimal total = BigDecimal.ZERO;
        int counted = 0;
        for (Contribution contribution : contributions) {
            BigDecimal value = readValue.apply(contribution.estimate());
            if (usable(value)) {
                total = total.add(value.multiply(contribution.referenceUnits()));
                counted++;
            }
        }
        BigDecimal value = counted == 0 ? null : total.divide(portions, MathContext.DECIMAL128)
                .setScale(decimals, RoundingMode.HALF_UP);
        return new Nutrient(value, counted > 0 && counted == expectedContributions);
    }

    private static boolean usable(BigDecimal value) {
        return value != null && value.signum() >= 0;
    }

    private record Contribution(BigDecimal referenceUnits, NutritionEstimate estimate) {
    }
}

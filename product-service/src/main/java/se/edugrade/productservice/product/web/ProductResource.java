package se.edugrade.productservice.product.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import se.edugrade.productservice.product.domain.NutritionEstimate;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public record ProductResource(
        String articleName,
        String articleNumber,
        String productCategory,
        String unit,
        BigDecimal unitQuantity,
        BigDecimal priceSEK,
        @JsonInclude(JsonInclude.Include.NON_NULL) NutritionEstimate nutritionEstimate,
        Allergens allergens
){
    public static ProductResource from (Product product) {
        return new ProductResource(
                product.getArticleName(),
                product.getArticleNumber(),
                product.getProductCategory().getDisplayName(),
                product.getUnitType().getAbbreviation(),
                product.getUnitQuantity(),
                product.getPriceSEK(),
                product.getNutritionEstimate(),
                Allergens.from(product)
        );
    }

    public record Allergens(Status status, List<String> contains, List<String> mayContain) {
        private static final String TRACE_SUFFIX = " (kan innehålla spår)";

        public enum Status { DECLARED, NONE_DECLARED, UNKNOWN, NOT_FOOD }

        private static Allergens from(Product product) {
            if (product.getProductCategory() == ProductCategory.FORBRUKNINGSVAROR) {
                return new Allergens(Status.NOT_FOOD, List.of(), List.of());
            }
            String declaration = product.getAllergenDeclaration();
            if (declaration == null || declaration.isBlank() || declaration.equals("Okänt")) {
                return new Allergens(Status.UNKNOWN, List.of(), List.of());
            }
            if (declaration.equals("Inga EU-14 angivna i projektets ingrediensdata")) {
                return new Allergens(Status.NONE_DECLARED, List.of(), List.of());
            }

            var contains = new ArrayList<String>();
            var mayContain = new ArrayList<String>();
            for (String entry : declaration.split(";")) {
                String allergen = entry.strip();
                if (allergen.endsWith(TRACE_SUFFIX)) {
                    mayContain.add(allergen.substring(0, allergen.length() - TRACE_SUFFIX.length()));
                } else {
                    contains.add(allergen);
                }
            }
            return new Allergens(Status.DECLARED, List.copyOf(contains), List.copyOf(mayContain));
        }
    }
}

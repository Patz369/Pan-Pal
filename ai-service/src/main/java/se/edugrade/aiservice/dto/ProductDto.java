package se.edugrade.aiservice.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Speglar svaret från product-service GET /api/products.
 *
 * productCategory kommer som visningsnamn, till exempel "Kyckling",
 * och unit som förkortning: "kg", "L" eller "st".
 * allergens används av ProductFilter för att filtrera enligt kostpreferenser.
 */
public record ProductDto(
        String articleName,
        String articleNumber,
        String productCategory,
        String unit,
        BigDecimal unitQuantity,
        BigDecimal priceSEK,
        Allergens allergens
) {
    // Utan allergenuppgifter, t.ex. i tester som inte behöver dem
    public ProductDto(String articleName, String articleNumber, String productCategory, String unit,
                      BigDecimal unitQuantity, BigDecimal priceSEK) {
        this(articleName, articleNumber, productCategory, unit, unitQuantity, priceSEK, null);
    }

    /** status är DECLARED, NONE_DECLARED, UNKNOWN eller NOT_FOOD (docs/contracts/product.md). */
    public record Allergens(String status, List<String> contains, List<String> mayContain) {
    }
}

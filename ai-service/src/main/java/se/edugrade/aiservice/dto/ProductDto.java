package se.edugrade.aiservice.dto;

import java.math.BigDecimal;

/**
 * Speglar svaret från product-service GET /api/products.
 *
 * productCategory kommer som visningsnamn, till exempel "Kyckling",
 * och unit som förkortning: "kg", "L" eller "st".
 */
public record ProductDto(
        String articleName,
        String articleNumber,
        String productCategory,
        String unit,
        BigDecimal unitQuantity,
        BigDecimal priceSEK
) {
}

package se.edugrade.aiservice.dto;

import java.math.BigDecimal;

/**
 * Speglar svaret från product-service GET /api/products.
 *
 * productCategory och unitType kommer som enum-namn, till exempel
 * "KYCKLING" och "KILOGRAM".
 */
public record ProductDto(
        String articleName,
        String articleNumber,
        String productCategory,
        String unitType,
        BigDecimal unitQuantity,
        BigDecimal priceSEK
) {
}

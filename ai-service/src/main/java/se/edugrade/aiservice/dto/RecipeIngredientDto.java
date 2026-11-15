package se.edugrade.aiservice.dto;

import java.math.BigDecimal;

/**
 * En ingrediens i ett AI-genererat recept.
 *
 * articleNumber är nyckeln till rätt avtalsprodukt.
 * articleName och unit används för läsbarhet och näringsberäkning.
 */
public record RecipeIngredientDto(
        String articleNumber,
        String articleName,
        BigDecimal amount,
        String unit
) {
}

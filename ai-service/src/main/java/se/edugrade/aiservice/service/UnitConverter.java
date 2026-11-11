package se.edugrade.aiservice.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Gör om en mängd till gram för näringsberäkning.
 */
@Component
public class UnitConverter {

    private static final BigDecimal THOUSAND = new BigDecimal("1000");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TEN = new BigDecimal("10");

    public BigDecimal toGrams(BigDecimal amount, String unit) {
        if (amount == null || amount.signum() <= 0) {
            throw new NutritionCalculationException("Mängden måste vara större än 0");
        }
        if (unit == null || unit.isBlank()) {
            throw new NutritionCalculationException("Enhet saknas");
        }

        String normalized = unit.trim().toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "kg", "kilogram" -> amount.multiply(THOUSAND);
            case "g", "gram" -> amount;
            case "l", "liter", "litre" -> amount.multiply(THOUSAND);
            case "dl", "deciliter" -> amount.multiply(HUNDRED);
            case "cl", "centiliter" -> amount.multiply(TEN);
            case "ml", "milliliter" -> amount;
            case "st", "styck", "stycken" -> throw new NutritionCalculationException(
                    "Kan inte räkna gram för enheten " + unit);
            default -> throw new NutritionCalculationException(
                    "Okänd enhet: " + unit);
        };
    }
}

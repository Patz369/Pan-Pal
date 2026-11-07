package se.edugrade.mealplanningservice.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Getter
public class RecipeIngredient {

    private final String articleNumber;
    private final String articleName;
    private final BigDecimal amount;
    private final String unit;
    private final BigDecimal packageSize;
    private final BigDecimal packagePrice;

    public RecipeIngredient(String articleNumber, String articleName, BigDecimal amount, String unit, BigDecimal packageSize, BigDecimal packagePrice) {
        this.articleNumber = Objects.requireNonNull(articleNumber, "Artikelnummer saknas");
        this.articleName = Objects.requireNonNull(articleName, "Artikelnamn saknas");
        this.amount = Objects.requireNonNull(amount, "Mängd saknas");
        this.unit = Objects.requireNonNull(unit, "Enhet saknas");
        this.packageSize = Objects.requireNonNull(packageSize, "Förpackningsstorlek saknas");
        this.packagePrice = Objects.requireNonNull(packagePrice, "Pris saknas");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Mängden får inte vara negativ");
        }
        if (packageSize.signum() <= 0) {
            throw new IllegalArgumentException("Förpackningsstorleken måste vara större än 0");
        }
        if (packagePrice.signum() < 0) {
            throw new IllegalArgumentException("Priset får inte vara negativt");
        }
    }

    public BigDecimal cost() {
        return packagePrice
                .multiply(amount)
                .divide(packageSize, 2, RoundingMode.HALF_UP);
    }
}

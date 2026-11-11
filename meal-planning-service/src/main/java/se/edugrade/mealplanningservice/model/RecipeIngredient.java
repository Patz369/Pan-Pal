package se.edugrade.mealplanningservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;

    @Column(nullable = false)
    private String articleNumber;

    @Column(nullable = false)
    private String articleName;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal amount;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal packageSize;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal packagePrice;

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

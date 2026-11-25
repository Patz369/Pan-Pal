package se.edugrade.productservice.product.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/** Projektets uppskattade näringsvärden från avtalslistan. */
@Embeddable
public record NutritionEstimate(
        @Column(name = "nutrition_basis", length = 16) String basis,
        @Column(name = "nutrition_energy_kcal", precision = 12, scale = 6) BigDecimal energyKcal,
        @Column(name = "nutrition_protein_g", precision = 12, scale = 6) BigDecimal proteinG,
        @Column(name = "nutrition_carbohydrates_g", precision = 12, scale = 6) BigDecimal carbohydratesG,
        @Column(name = "nutrition_fat_g", precision = 12, scale = 6) BigDecimal fatG
) {}

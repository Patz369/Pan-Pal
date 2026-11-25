package se.edugrade.mealplanningservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(String articleNumber, String articleName, String unit,
                         BigDecimal unitQuantity, BigDecimal priceSEK, NutritionEstimate nutritionEstimate) {
    public ProductDto(String articleNumber, String articleName, String unit,
                      BigDecimal unitQuantity, BigDecimal priceSEK) {
        this(articleNumber, articleName, unit, unitQuantity, priceSEK, null);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record NutritionEstimate(String basis, BigDecimal energyKcal, BigDecimal proteinG,
                                    BigDecimal carbohydratesG, BigDecimal fatG) {
    }
}

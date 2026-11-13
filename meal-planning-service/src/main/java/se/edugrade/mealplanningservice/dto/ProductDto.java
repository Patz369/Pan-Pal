package se.edugrade.mealplanningservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(String articleNumber, String articleName, String unitType,
                         BigDecimal unitQuantity, BigDecimal priceSEK) {
}

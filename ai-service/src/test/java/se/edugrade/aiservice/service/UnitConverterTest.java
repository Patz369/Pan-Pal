package se.edugrade.aiservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnitConverterTest {

    private final UnitConverter unitConverter = new UnitConverter();

    @Test
    @DisplayName("toGrams converts kg to grams")
    void toGrams_kilogram() {
        assertThat(unitConverter.toGrams(new BigDecimal("0.5"), "kg"))
                .isEqualByComparingTo("500");
    }

    @Test
    @DisplayName("toGrams keeps grams")
    void toGrams_gram() {
        assertThat(unitConverter.toGrams(new BigDecimal("250"), "g"))
                .isEqualByComparingTo("250");
    }

    @Test
    @DisplayName("toGrams converts liters to grams")
    void toGrams_liter() {
        assertThat(unitConverter.toGrams(new BigDecimal("0.1"), "L"))
                .isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("toGrams converts deciliters to grams")
    void toGrams_deciliter() {
        assertThat(unitConverter.toGrams(new BigDecimal("2"), "dl"))
                .isEqualByComparingTo("200");
    }

    @Test
    @DisplayName("toGrams throws for pieces because weight per piece is unknown")
    void toGrams_pieces_throws() {
        assertThatThrownBy(() -> unitConverter.toGrams(new BigDecimal("2"), "st"))
                .isInstanceOf(NutritionCalculationException.class)
                .hasMessageContaining("st");
    }

    @Test
    @DisplayName("toGrams throws for unknown units")
    void toGrams_unknownUnit_throws() {
        assertThatThrownBy(() -> unitConverter.toGrams(new BigDecimal("1"), "kanna"))
                .isInstanceOf(NutritionCalculationException.class)
                .hasMessageContaining("Okänd enhet");
    }
}

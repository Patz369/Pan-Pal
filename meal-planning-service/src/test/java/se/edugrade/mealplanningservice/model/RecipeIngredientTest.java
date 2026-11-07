package se.edugrade.mealplanningservice.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecipeIngredientTest {

    private RecipeIngredient notfars(String amount) {
        return new RecipeIngredient("AVT-0001", "Nötfärs 10 %, kyld",
                new BigDecimal(amount), "kg",
                new BigDecimal("10"),
                new BigDecimal("1040.00"));
    }

    @Test
    @DisplayName("Kostnaden räknas på exakt använd mängd")
    void cost_exactAmount() {
        assertThat(notfars("2.5").cost()).isEqualByComparingTo("260.00");
    }


    @Test
    @DisplayName("Mängden 0 ger kostnaden 0")
    void cost_zeroAmount() {
        assertThat(notfars("0").cost()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("Negativ mängd ger ett fel")
    void negativeAmount_throws() {
        assertThatThrownBy(() -> notfars("-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Mängden får inte vara negativ");
    }

    @Test
    @DisplayName("Förpackningsstorlek 0 ger ett fel")
    void zeroPackageSize_throws() {
        assertThatThrownBy(() -> new RecipeIngredient("AVT-0001", "Nötfärs",
                new BigDecimal("1"), "kg", BigDecimal.ZERO,
                new BigDecimal("1040.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Förpackningsstorleken måste vara större än 0");
    }
}

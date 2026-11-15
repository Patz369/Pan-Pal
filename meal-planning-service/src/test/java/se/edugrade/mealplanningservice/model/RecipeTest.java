package se.edugrade.mealplanningservice.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecipeTest {

    private static final String NOTFARS_NAME = "Nötfärs 10 %, kyld";
    private static final String KYCKLING_NAME = "Kycklingbröstfilé, kyld";


    @Test
    @DisplayName("Totalkostnad med en ingrediens")
    void totalCost_oneIngredient() {
        Recipe recipe = new Recipe("Köttfärssås", 8, "Bryn färsen och låt såsen puttra.", List.of(createNotfars()));

        assertThat(recipe.totalCost()).isEqualByComparingTo("260.00");
    }

    @Test
    @DisplayName("Totalkostnad är summan av alla ingredienser")
    void totalCost_severalIngriedients() {
        Recipe recipe = new Recipe("Kött och kyckling", 8, "Tillaga köttet och kycklingen ordentligt.", List.of(createNotfars(), createKyckling()));

        assertThat(recipe.totalCost()).isEqualByComparingTo("370.40");
    }

    @Test
    @DisplayName("Kostnad per portion är totalkostnad delat med antal portioner")
    void costPerPortion() {
        Recipe recipe = new Recipe("Köttfärssås", 8, "Bryn färsen och låt såsen puttra.", List.of(createNotfars()));

        assertThat(recipe.costPerPortion()).isEqualByComparingTo("32.50");
    }

    @Test
    @DisplayName("Kostnad per portion avrundas till två decimaler")
    void costPerPortion_isRounded() {
        RecipeIngredient item = new RecipeIngredient("AVT-9999", "Testvara",
                BigDecimal.ONE, "st", BigDecimal.ONE, new BigDecimal("100.00"));
        Recipe recipe = new Recipe("Test", 3, "Tillaga rätten enligt receptet.", List.of(item));

        assertThat(recipe.costPerPortion()).isEqualByComparingTo("33.33");
    }

    @Test
    @DisplayName("Recept utan ingredienser kostar 0")
    void totalCost_noIngredients() {
        Recipe recipe = new Recipe("Tomt recept", 4, "Inga ingredienser behövs.", List.of());

        assertThat(recipe.totalCost()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("0 portioner ger ett fel")
    void zeroPortions_throws() {
        assertThatThrownBy(() -> new Recipe("Köttfärssås", 0, "Bryn färsen och låt såsen puttra.", List.of(createNotfars())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Antal portioner måste vara större än 0");
    }

    private RecipeIngredient createNotfars() {
        return new RecipeIngredient("AVT-0001", NOTFARS_NAME,
                new BigDecimal("2.5"), "kg", new BigDecimal("10"), new BigDecimal("1040.00"));
    }

    private RecipeIngredient createKyckling() {
        return new RecipeIngredient("AVT-0013", KYCKLING_NAME,
                new BigDecimal("1.2"), "kg", new BigDecimal("10"), new BigDecimal("920.00"));
    }
}

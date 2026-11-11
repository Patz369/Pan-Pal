package se.edugrade.aiservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.edugrade.aiservice.dto.LivsmedelsverketFoodDto;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class FoodMatcherTest {

    private final FoodMatcher foodMatcher = new FoodMatcher();

    private final List<LivsmedelsverketFoodDto> foods = List.of(
            new LivsmedelsverketFoodDto(845, "Pasta kokt u. salt"),
            new LivsmedelsverketFoodDto(2189, "Rapsolja"),
            new LivsmedelsverketFoodDto(1234, "Nötfärs 10 %"),
            new LivsmedelsverketFoodDto(999, "Kyckling bröstfilé"),
            new LivsmedelsverketFoodDto(555, "Tomat krossad konserv")
    );

    @Test
    @DisplayName("findBestMatch matches an exact food name")
    void findBestMatch_exactName_returnsFood() {
        Optional<LivsmedelsverketFoodDto> match =
                foodMatcher.findBestMatch("Rapsolja", foods);

        assertThat(match).isPresent();
        assertThat(match.get().nummer()).isEqualTo(2189);
    }

    @Test
    @DisplayName("findBestMatch ignores preparation words like kyld")
    void findBestMatch_productWithPreparationWord_returnsFood() {
        Optional<LivsmedelsverketFoodDto> match =
                foodMatcher.findBestMatch("Nötfärs 10 %, kyld", foods);

        assertThat(match).isPresent();
        assertThat(match.get().nummer()).isEqualTo(1234);
    }

    @Test
    @DisplayName("findBestMatch handles compound words like kycklingfilé")
    void findBestMatch_compoundWord_returnsFood() {
        Optional<LivsmedelsverketFoodDto> match =
                foodMatcher.findBestMatch("Kycklingfilé", foods);

        assertThat(match).isPresent();
        assertThat(match.get().nummer()).isEqualTo(999);
    }

    @Test
    @DisplayName("findBestMatch handles singular/plural differences")
    void findBestMatch_pluralDifference_returnsFood() {
        Optional<LivsmedelsverketFoodDto> match =
                foodMatcher.findBestMatch("Krossade tomater", foods);

        assertThat(match).isPresent();
        assertThat(match.get().nummer()).isEqualTo(555);
    }

    @Test
    @DisplayName("findBestMatch returns empty when nothing matches")
    void findBestMatch_unknownProduct_returnsEmpty() {
        assertThat(foodMatcher.findBestMatch("Okänd produkt", foods)).isEmpty();
    }
}

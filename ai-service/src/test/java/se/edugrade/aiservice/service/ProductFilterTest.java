package se.edugrade.aiservice.service;

import org.junit.jupiter.api.Test;
import se.edugrade.aiservice.dto.ProductDto;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductFilterTest {

    private final ProductFilter filter = new ProductFilter();

    private static ProductDto product(String name, String category, String status, List<String> contains, List<String> mayContain) {
        return new ProductDto(name, "AVT-" + name.hashCode(), category, "kg", BigDecimal.ONE, BigDecimal.TEN,
                new ProductDto.Allergens(status, contains, mayContain));
    }

    private static ProductDto plain(String name, String category) {
        return product(name, category, "NONE_DECLARED", List.of(), List.of());
    }

    private static final ProductDto CARROT = plain("Morot", "Färska grönsaker");
    private static final ProductDto MINCE = plain("Nötfärs 10 %, kyld", "Nötkött");
    private static final ProductDto SALMON = product("Laxfilé", "Fisk och skaldjur", "DECLARED", List.of("Fisk"), List.of());
    private static final ProductDto FISH_SAUCE = product("Fisksås", "Såser och smaksättare", "DECLARED", List.of("Fisk"), List.of());
    private static final ProductDto MEAT_STOCK = plain("Köttbuljong", "Buljong och fond");
    private static final ProductDto VEG_STOCK = plain("Grönsaksbuljong", "Buljong och fond");
    private static final ProductDto MILK = product("Mellanmjölk", "Mejeri", "DECLARED", List.of("Mjölk"), List.of());
    private static final ProductDto PESTO_WITH_MILK = product("Pesto", "Såser och smaksättare", "DECLARED", List.of("Mjölk"), List.of());
    private static final ProductDto HONEY = plain("Honung", "Vinäger och smaksättare");
    private static final ProductDto HONEYDEW = plain("Honungsmelon", "Färsk frukt och bär");
    private static final ProductDto PASTA = product("Pasta", "Pasta, gryn och torrvaror", "DECLARED", List.of("Spannmål som innehåller gluten"), List.of());
    private static final ProductDto OATS_WITH_TRACES = product("Havregryn", "Pasta, gryn och torrvaror", "DECLARED", List.of(), List.of("Spannmål som innehåller gluten"));
    private static final ProductDto SOY_WITH_MILK_TRACES = product("Sojadryck", "Mejeri och alternativ", "DECLARED", List.of("Soja"), List.of("Mjölk"));
    private static final ProductDto NAPKINS = product("Servetter", "Förbrukningsvaror", "NOT_FOOD", List.of(), List.of());

    private static final List<ProductDto> ALL = List.of(CARROT, MINCE, SALMON, FISH_SAUCE, MEAT_STOCK, VEG_STOCK, MILK,
            PESTO_WITH_MILK, HONEY, HONEYDEW, PASTA, OATS_WITH_TRACES, SOY_WITH_MILK_TRACES, NAPKINS);

    @Test
    void utanPreferenserTasBaraForbrukningsvarorBort() {
        assertThat(filter.filter(ALL, null)).hasSize(ALL.size() - 1).doesNotContain(NAPKINS);
        assertThat(filter.filter(ALL, List.of())).hasSize(ALL.size() - 1);
    }

    @Test
    void vegetariskTarBortKottFiskOchKottbuljongMenBehallerMejeri() {
        assertThat(filter.filter(ALL, List.of("vegetarisk")))
                .doesNotContain(MINCE, SALMON, FISH_SAUCE, MEAT_STOCK)
                .contains(CARROT, VEG_STOCK, MILK, HONEY);
    }

    @Test
    void veganskTarBortAllaAnimaliskaProdukterMenInteSpar() {
        assertThat(filter.filter(ALL, List.of("vegansk")))
                .doesNotContain(MINCE, SALMON, FISH_SAUCE, MEAT_STOCK, MILK, PESTO_WITH_MILK, HONEY)
                .contains(CARROT, VEG_STOCK, HONEYDEW, SOY_WITH_MILK_TRACES);
    }

    @Test
    void glutenfriTarBortGlutenAvenSomSpar() {
        assertThat(filter.filter(ALL, List.of("glutenfri")))
                .doesNotContain(PASTA, OATS_WITH_TRACES)
                .contains(CARROT, MILK);
    }

    @Test
    void laktosfriTarBortMjolkMenInteSpar() {
        assertThat(filter.filter(ALL, List.of("laktosfri")))
                .doesNotContain(MILK, PESTO_WITH_MILK)
                .contains(SOY_WITH_MILK_TRACES, CARROT);
    }

    @Test
    void flerPreferenserKombineras() {
        assertThat(filter.filter(ALL, List.of("vegansk", "glutenfri")))
                .containsExactlyInAnyOrder(CARROT, VEG_STOCK, HONEYDEW, SOY_WITH_MILK_TRACES);
    }

    @Test
    void produkterUtanAllergenuppgifterFiltrerasPaKategoriOchNamn() {
        ProductDto chickenWithoutAllergens = new ProductDto("Kycklingfilé", "AVT-1", "Kyckling", "kg", BigDecimal.ONE, BigDecimal.TEN);
        ProductDto beanWithoutAllergens = new ProductDto("Smörbönor", "AVT-2", "Baljväxter", "kg", BigDecimal.ONE, BigDecimal.TEN);

        assertThat(filter.filter(List.of(chickenWithoutAllergens, beanWithoutAllergens), List.of("vegansk")))
                .containsExactly(beanWithoutAllergens);
    }
}

package se.edugrade.productservice.productimport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import se.edugrade.productservice.product.domain.Product;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ProductImportServiceTest {

    @Test
    void importsProductsFromAgreementFile() throws Exception {

        List<Product> products;
        try (var csv = getClass().getResourceAsStream("/avtalslista.csv")) {
            products = new ProductImportService().importProducts(csv);
        }

        assertThat(products).hasSize(432);
        assertThat(products.stream().filter(product -> product.getNutritionEstimate() != null)).hasSize(431);
        assertThat(product(products, "AVT-0001").getNutritionEstimate().basis()).isEqualTo("per_100_g");
        assertThat(product(products, "AVT-0001").getNutritionEstimate().proteinG()).isEqualByComparingTo("20");
        assertThat(product(products, "AVT-0089").getNutritionEstimate().basis()).isEqualTo("per_100_ml");
        assertThat(product(products, "AVT-0093").getNutritionEstimate().basis()).isEqualTo("per_piece");
        assertThat(product(products, "AVT-0236").getAllergenDeclaration()).isEqualTo("Okänt");
        assertThat(product(products, "AVT-0329").getNutritionEstimate()).isNull();
        assertThat(product(products, "AVT-0329").getAllergenDeclaration()).isEqualTo("Ej livsmedel");
    }

    @Test
    void acceptsLegacyFileWithoutNewColumns() {
        var csv = new ByteArrayInputStream(("Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr)\n"
                + "AVT-0001;Nötfärs;Nötkött;kg;10;1040\n").getBytes(StandardCharsets.UTF_8));

        var product = new ProductImportService().importProducts(csv).getFirst();

        assertThat(product.getNutritionEstimate()).isNull();
        assertThat(product.getAllergenDeclaration()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{", "null", "{\"basis\":\"kg\",\"energyKcal\":100,\"proteinG\":1,\"carbohydratesG\":2,\"fatG\":3}",
            "{\"basis\":\"per_100_g\",\"energyKcal\":100,\"proteinG\":\"1\",\"carbohydratesG\":2,\"fatG\":3}",
            "{\"basis\":\"per_100_g\",\"energyKcal\":100,\"proteinG\":-1,\"carbohydratesG\":2,\"fatG\":3}",
            "{\"basis\":\"per_100_g\",\"energyKcal\":100,\"carbohydratesG\":2,\"fatG\":3}",
            "{\"basis\":\"per_100_g\",\"energyKcal\":100,\"proteinG\":1,\"carbohydratesG\":2,\"fatG\":3} {}",
            "{\"basis\":\"per_100_g\",\"energyKcal\":100,\"proteinG\":1,\"proteinG\":2,\"carbohydratesG\":2,\"fatG\":3}"
    })
    void rejectsInvalidNutrition(String nutrition) {
        var csv = new ByteArrayInputStream(csvWithNutrition(nutrition).getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> new ProductImportService().importProducts(csv))
                .isInstanceOf(CsvParsingException.class).hasMessageContaining("rad 2 (AVT-0001)");
    }

    static String csvWithNutrition(String nutrition) {
        return "Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr);Näringsvärden (fiktiva uppskattningar)\n"
                + "AVT-0001;Nötfärs;Nötkött;kg;10;1040;\"" + nutrition.replace("\"", "\"\"") + "\"\n";
    }

    private Product product(List<Product> products, String articleNumber) {
        return products.stream().filter(product -> product.getArticleNumber().equals(articleNumber)).findFirst().orElseThrow();
    }
}

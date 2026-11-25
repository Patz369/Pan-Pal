package se.edugrade.productservice.productimport;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Service;
import se.edugrade.productservice.product.domain.NutritionEstimate;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;
import se.edugrade.productservice.product.domain.UnitType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

//AI assisted class
@Service
public class ProductImportService {

    private static final String NUTRITION_COLUMN = "Näringsvärden (fiktiva uppskattningar)";
    private static final String ALLERGEN_COLUMN = "Allergener (EU 14, utifrån projektets ingrediensdata)";
    private static final String NOT_FOOD = "Ej livsmedel";
    private static final Set<String> NUTRITION_BASES = Set.of("per_100_g", "per_100_ml", "per_piece");
    private static final JsonMapper NUTRITION_JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS, DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .build();

    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader()
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .setIgnoreEmptyLines(true)
            .build();

    public List<Product> importProducts(InputStream inputStream) {

        /*
         * BOMInputStream tar bort det osynliga BOM-tecknet som Excel
         * lägger först i "CSV UTF-8"-filer. Utan det hittas inte
         * första kolumnens rubrik.
         */
        try (Reader reader = new InputStreamReader(
                BOMInputStream.builder()
                        .setInputStream(inputStream)
                        .get(),
                StandardCharsets.UTF_8);
             CSVParser parser = CSV_FORMAT.parse(reader)) {

            List<Product> products = new ArrayList<>();
            Set<String> articleNumbers = new HashSet<>();

            for (CSVRecord record : parser) {

                String articleNumber =
                        value(record, "Artikelnummer");

                /*
                 * Skip category rows:
                 *
                 * ;Nötkött – Kyld;;;;;;;;
                 * ;Kyckling – Fryst;;;;;;
                 */
                if (articleNumber == null ||
                        articleNumber.isBlank()) {
                    continue;
                }

                try {
                    if (!articleNumbers.add(articleNumber.toUpperCase(Locale.ROOT))) {
                        throw new IllegalArgumentException("dubbelt artikelnummer");
                    }
                    ProductCategory category = ProductCategory.from(required(record, "Kategori"));

                    /*
                     * "Total nettomängd" anges alltid i kolumnen "Enhet":
                     * 10 kg nötfärs, 10 L mjölk, 180 st ägg.
                     */
                    Product product = new Product(
                            required(record, "Benämning"),
                            articleNumber,
                            category,
                            UnitType.from(
                                    required(record, "Enhet")
                            ),
                            parseBigDecimal(
                                    required(record, "Total nettomängd")
                            ),
                            parseBigDecimal(
                                    required(record, "Pris per försäljningsenhet (kr)")
                            ),
                            parseNutrition(value(record, NUTRITION_COLUMN), category),
                            value(record, ALLERGEN_COLUMN)
                    );

                    products.add(product);

                } catch (IllegalArgumentException e) {
                    // Fångar även NumberFormatException.
                    // +1 för rubrikraden, så att numret stämmer med radnumret i Excel.
                    String reason = e instanceof NumberFormatException
                            ? "ogiltigt tal"
                            : e.getMessage();
                    throw new CsvParsingException(
                            "rad " + (record.getRecordNumber() + 1)
                                    + " (" + articleNumber + "): "
                                    + reason,
                            e
                    );
                }
            }

            if (products.isEmpty()) {
                throw new CsvParsingException(
                        "inga produkter i filen",
                        null
                );
            }

            return products;

        } catch (IOException e) {
            throw new CsvParsingException(
                    "filen är inte en giltig CSV",
                    e
            );
        }
    }

    /*
     * Returnerar null om kolumnen saknas på raden,
     * t.ex. kategorirader med färre semikolon.
     */
    private String value(CSVRecord record, String column) {

        return record.isSet(column)
                ? record.get(column)
                : null;
    }

    private String required(CSVRecord record, String column) {

        String value = value(record, column);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "'" + column + "' saknas"
            );
        }

        return value;
    }

    private NutritionEstimate parseNutrition(String value, ProductCategory category) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (category == ProductCategory.FORBRUKNINGSVAROR && NOT_FOOD.equals(value)) {
            return null;
        }
        if (category == ProductCategory.FORBRUKNINGSVAROR) {
            throw new IllegalArgumentException("näringsfältet för en förbrukningsvara ska vara 'Ej livsmedel' eller tomt");
        }

        try {
            JsonNode nutrition = NUTRITION_JSON.readTree(value);
            JsonNode basis = nutrition.get("basis");
            if (!nutrition.isObject() || nutrition.size() != 5 || basis == null || !basis.isString()
                    || !NUTRITION_BASES.contains(basis.stringValue())) {
                throw new IllegalArgumentException("näringsvärden ska ha en giltig mängdgrund och fyra näringsvärden");
            }
            return new NutritionEstimate(basis.stringValue(), nutrient(nutrition, "energyKcal"),
                    nutrient(nutrition, "proteinG"), nutrient(nutrition, "carbohydratesG"), nutrient(nutrition, "fatG"));
        } catch (JacksonException e) {
            throw new IllegalArgumentException("näringsfältet innehåller ogiltig JSON", e);
        }
    }

    private BigDecimal nutrient(JsonNode nutrition, String field) {
        JsonNode node = nutrition.get(field);
        if (node == null || !node.isNumber()) {
            throw new IllegalArgumentException("näringsvärdet '" + field + "' ska vara ett tal");
        }
        BigDecimal number = node.decimalValue().stripTrailingZeros();
        if (number.signum() < 0 || number.scale() > 6 || (long) number.precision() - number.scale() > 6) {
            throw new IllegalArgumentException("näringsvärdet '" + field + "' ska vara minst noll och ha högst sex heltalssiffror och sex decimaler");
        }
        return number;
    }

    /*
     * Hanterar svenskt format: "1 234,50" -> 1234.50
     * (\u00A0 är det hårda mellanslag Excel använder som tusentalsavgränsare)
     */
    private BigDecimal parseBigDecimal(String value) {

        return new BigDecimal(
                value.replace("\u00A0", "")
                        .replace(" ", "")
                        .replace(",", ".")
        );
    }
}

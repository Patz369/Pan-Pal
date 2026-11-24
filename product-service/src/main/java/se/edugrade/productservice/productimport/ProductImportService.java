package se.edugrade.productservice.productimport;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;
import se.edugrade.productservice.product.domain.UnitType;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

//AI assisted class
@Service
public class ProductImportService {

    /*
     * Sökväg relativt src/main/resources.
     * Ligger filen i resources/data/ blir det "data/avtalslista.csv".
     */
    private static final String CSV_FILE_PATH = "avtalslista.csv";

    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader()
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .setIgnoreEmptyLines(true)
            .build();

    public List<Product> importProducts() {

        try (InputStream inputStream =
                     new ClassPathResource(CSV_FILE_PATH).getInputStream()) {

            return importProducts(inputStream);

        } catch (IOException e) {
            throw new CsvParsingException(
                    "Failed to open CSV file at: classpath:" + CSV_FILE_PATH,
                    e
            );
        }
    }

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

                    /*
                     * "Total nettomängd" anges alltid i kolumnen "Enhet":
                     * 10 kg nötfärs, 10 L mjölk, 180 st ägg.
                     */
                    Product product = new Product(
                            required(record, "Benämning"),
                            articleNumber,
                            ProductCategory.from(
                                    required(record, "Kategori")
                            ),
                            UnitType.from(
                                    required(record, "Enhet")
                            ),
                            parseBigDecimal(
                                    required(record, "Total nettomängd")
                            ),
                            parseBigDecimal(
                                    required(record, "Pris per försäljningsenhet (kr)")
                            )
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
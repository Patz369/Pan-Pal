package se.edugrade.productservice.productimport;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import se.edugrade.productservice.product.Product;
import se.edugrade.productservice.product.ProductCategory;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductImportService {

    private static final String CSV_FILE_PATH = "avtalslista.csv";

    public List<Product> importProducts() {

        try (InputStream inputStream =
                     new FileInputStream(CSV_FILE_PATH)) {

            return importProducts(inputStream);

        } catch (IOException e) {
            throw new CsvParsingException(
                    "Failed to open CSV file at: " + CSV_FILE_PATH,
                    e
            );
        }
    }

    public List<Product> importProducts(InputStream inputStream) {

        try {

            CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                    .setDelimiter(';')
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .build();

            Reader reader = new InputStreamReader(inputStream);

            CSVParser parser = new CSVParser(
                    reader,
                    csvFormat
            );

            List<Product> products = new ArrayList<>();

            for (CSVRecord record : parser) {

                String articleNumber =
                        record.get("Artikelnummer");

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

                Product product = new Product(
                        record.get("Benämning"),
                        articleNumber,
                        ProductCategory.from(
                                record.get("Kategori")
                        ),
                        parseBigDecimal(
                                record.get("Total nettomängd")
                        ),
                        parseBigDecimal(
                                record.get("Pris per försäljningsenhet (kr)")
                        )
                );

                products.add(product);
            }

            return products;

        } catch (IOException e) {
            throw new CsvParsingException(
                    "Failed to parse CSV",
                    e
            );
        }
    }

    private BigDecimal parseBigDecimal(String value) {

        if (value == null || value.isBlank()) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(
                value.trim()
                        .replace(",", ".")
        );
    }
}
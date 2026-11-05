package se.edugrade.productservice;
import org.junit.jupiter.api.Test;
import se.edugrade.productservice.product.Product;
import se.edugrade.productservice.productimport.ProductImportService;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ProductImportServiceTest {

    @Test
    void importsProductsFromAgreementFile() {

        List<Product> products = new ProductImportService().importProducts();

        System.out.println("Importerade produkter: " + products.size());
        products.stream()
                .limit(5)
                .forEach(p -> System.out.println(p.getArticleNumber() + " | " + p.getArticleName()));

        assertFalse(products.isEmpty());
    }
}

package se.edugrade.productservice.productimport;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import se.edugrade.productservice.product.persistence.ProductRepository;

@Component
public class ProductImportRunner implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final ProductImportService productImportService;

    public ProductImportRunner(
            ProductRepository productRepository,
            ProductImportService productImportService
    ) {
        this.productRepository = productRepository;
        this.productImportService = productImportService;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        productRepository.saveAll(productImportService.importProducts());
    }
}

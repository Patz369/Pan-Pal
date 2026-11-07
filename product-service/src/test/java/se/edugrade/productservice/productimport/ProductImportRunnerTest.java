package se.edugrade.productservice.productimport;

import org.junit.jupiter.api.Test;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.persistence.ProductRepository;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductImportRunnerTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final ProductImportService productImportService = mock(ProductImportService.class);
    private final ProductImportRunner runner =
            new ProductImportRunner(productRepository, productImportService);

    @Test
    void importsAndSavesProductsWhenDatabaseIsEmpty() throws Exception {
        List<Product> products = List.of(mock(Product.class), mock(Product.class));
        when(productRepository.count()).thenReturn(0L);
        when(productImportService.importProducts()).thenReturn(products);

        runner.run();

        verify(productImportService).importProducts();
        verify(productRepository).saveAll(products);
    }

    @Test
    void skipsImportWhenDatabaseAlreadyContainsProducts() throws Exception {
        when(productRepository.count()).thenReturn(1L);

        runner.run();

        verify(productImportService, never()).importProducts();
        verify(productRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }
}

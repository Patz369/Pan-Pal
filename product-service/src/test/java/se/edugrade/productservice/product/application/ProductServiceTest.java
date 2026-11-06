package se.edugrade.productservice.product.application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;
import se.edugrade.productservice.product.domain.UnitType;
import se.edugrade.productservice.product.persistence.ProductRepository;
import se.edugrade.productservice.product.web.ProductResource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("findAll maps every Product toa ProductResource")
    void findAll_returnMappedProducts() {
        Product product = new Product(
                "Nötfärs 10 %, kyld", "AVT-0001",
                ProductCategory.NOTKOTT, UnitType.KILOGRAM,
                new BigDecimal("10"), new BigDecimal("1040.00"));
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<ProductResource> result = productService.findAll();

        assertThat(result).hasSize(1);
        ProductResource resource = result.get(0);
        assertThat(resource.articleName()).isEqualTo("Nötfärs 10 %, kyld");
        assertThat(resource.articleNumber()).isEqualTo("AVT-0001");
        assertThat(resource.productCategory()).isEqualTo(ProductCategory.NOTKOTT);
        assertThat(resource.unitType()).isEqualTo(UnitType.KILOGRAM);
        assertThat(resource.priceSEK()).isEqualByComparingTo("1040.00");
    }

    @Test
    @DisplayName("findAll returns an empty list when there are no products")
    void findAll_noProduct_returnEmptyList() {
        when(productRepository.findAll()).thenReturn(List.of());

        assertThat(productService.findAll()).isEmpty();
    }
}

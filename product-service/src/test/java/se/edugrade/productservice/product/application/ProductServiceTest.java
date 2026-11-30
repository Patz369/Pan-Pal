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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    @DisplayName("findAll maps every Product to a ProductResource")
    void findAll_returnMappedProducts() {
        Product product = new Product(
                "Nötfärs 10 %, kyld", "AVT-0001",
                ProductCategory.NOTKOTT, UnitType.KILOGRAM,
                new BigDecimal("10"), new BigDecimal("1040.00"));
        when(productRepository.findAllByOwnerSubject("alice")).thenReturn(List.of(product));

        List<ProductResource> result = productService.findAll("alice");

        assertThat(result).hasSize(1);
        ProductResource resource = result.get(0);
        assertThat(resource.articleName()).isEqualTo("Nötfärs 10 %, kyld");
        assertThat(resource.articleNumber()).isEqualTo("AVT-0001");
        assertThat(resource.productCategory()).isEqualTo("Nötkött");
        assertThat(resource.unit()).isEqualTo("kg");
        assertThat(resource.priceSEK()).isEqualByComparingTo("1040.00");
    }

    @Test
    @DisplayName("findAll returns an empty list when there are no products")
    void findAll_noProduct_returnEmptyList() {
        when(productRepository.findAllByOwnerSubject("alice")).thenReturn(List.of());

        assertThat(productService.findAll("alice")).isEmpty();
    }

    @Test
    @DisplayName("search returns a product on an exact article number")
    void search_exactArticleNumber_returnsMatch() {
        Product product = createProduct("Nötfärs 10 %, kyld", "AVT-0001");
        when(productRepository.findByOwnerSubjectAndArticleNumberIgnoreCase("alice", "AVT-0001"))
                .thenReturn(Optional.of(product));

        List<ProductResource> result = productService.search("alice", " AVT-0001 ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).articleNumber()).isEqualTo("AVT-0001");
    }

    @Test
    @DisplayName("search returns products when the name contains the term")
    void search_nameContains_returnsMatches() {
        Product product = createProduct("Nötfärs 10 %, kyld", "AVT-0001");
        when(productRepository.findByOwnerSubjectAndArticleNumberIgnoreCase("alice", "nöt")).thenReturn(Optional.empty());
        when(productRepository.findByOwnerSubjectAndArticleNameContainingIgnoreCase("alice", "nöt"))
                .thenReturn(List.of(product));

        List<ProductResource> result = productService.search("alice", " nöt ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).articleName()).isEqualTo("Nötfärs 10 %, kyld");
    }

    @Test
    @DisplayName("search does not match a partial article number")
    void search_partialArticleNumber_returnsEmptyList() {
        when(productRepository.findByOwnerSubjectAndArticleNumberIgnoreCase("alice", "0001")).thenReturn(Optional.empty());
        when(productRepository.findByOwnerSubjectAndArticleNameContainingIgnoreCase("alice", "0001")).thenReturn(List.of());

        assertThat(productService.search("alice", "0001")).isEmpty();
    }

    @Test
    @DisplayName("search with a blank term returns all products")
    void search_blank_returnsAllProducts() {
        Product product = createProduct("Nötfärs 10 %, kyld", "AVT-0001");
        when(productRepository.findAllByOwnerSubject("alice")).thenReturn(List.of(product));

        List<ProductResource> result = productService.search("alice", "   ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).articleNumber()).isEqualTo("AVT-0001");
    }

    @Test
    @DisplayName("search returns an empty list when nothing matches")
    void search_noMatches_returnsEmptyList() {
        when(productRepository.findByOwnerSubjectAndArticleNumberIgnoreCase("alice", "xyz")).thenReturn(Optional.empty());
        when(productRepository.findByOwnerSubjectAndArticleNameContainingIgnoreCase("alice", "xyz")).thenReturn(List.of());

        assertThat(productService.search("alice", "xyz")).isEmpty();
    }

    private Product createProduct(String articleName, String articleNumber) {
        return new Product(
                articleName, articleNumber,
                ProductCategory.NOTKOTT, UnitType.KILOGRAM,
                new BigDecimal("10"), new BigDecimal("1040.00"));
    }
}

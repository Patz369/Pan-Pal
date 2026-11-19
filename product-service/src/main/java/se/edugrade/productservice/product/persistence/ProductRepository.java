package se.edugrade.productservice.product.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByArticleNumber(String articleNumber);

    List<Product> findByArticleNumberIn(List<String> articleNumbers);

    List<Product> findByProductCategory(ProductCategory category);

    Optional<Product> findByArticleNumberIgnoreCase(String articleNumber);

    List<Product> findByArticleNameContainingIgnoreCase(String articleName);
}

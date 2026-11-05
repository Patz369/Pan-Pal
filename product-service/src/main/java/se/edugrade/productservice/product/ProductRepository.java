package se.edugrade.productservice.product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByArticleNumber(String articleNumber);

    List<Product> findByArticleNumberIn(List<String> articleNumbers);

    List<Product> findByProductCategory(ProductCategory category);
}

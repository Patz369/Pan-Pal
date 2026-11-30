package se.edugrade.productservice.product.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.edugrade.productservice.product.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOwnerSubject(String ownerSubject);

    Optional<Product> findByOwnerSubjectAndArticleNumberIgnoreCase(String ownerSubject, String articleNumber);

    List<Product> findByOwnerSubjectAndArticleNameContainingIgnoreCase(String ownerSubject, String articleName);

    @Modifying
    @Query("delete from Product p where p.ownerSubject = :ownerSubject")
    void deleteAllByOwnerSubjectInBatch(@Param("ownerSubject") String ownerSubject);
}

package se.edugrade.productservice.product.persistence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.edugrade.productservice.product.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOwnerSubject(String ownerSubject);

    List<Product> findAllByOwnerSubjectAndProductListId(String ownerSubject, String productListId);

    Optional<Product> findByOwnerSubjectAndArticleNumberIgnoreCase(String ownerSubject, String articleNumber);

    List<Product> findByOwnerSubjectAndArticleNameContainingIgnoreCase(String ownerSubject, String articleName);

    @Modifying
    @Query("delete from Product p where p.ownerSubject = :owner and p.productListId = :listId")
    void deleteListProductsInBatch(@Param("owner") String owner, @Param("listId") String listId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.ownerSubject = :ownerSubject")
    List<Product> lockOwnerProducts(@Param("ownerSubject") String ownerSubject);

    @Query("""
            select p.productListId as listId, count(p) as rowCount
            from Product p where p.ownerSubject = :ownerSubject group by p.productListId
            """)
    List<ListCount> countRowsByList(@Param("ownerSubject") String ownerSubject);

    interface ListCount {
        String getListId();
        long getRowCount();
    }
}

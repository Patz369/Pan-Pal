package se.edugrade.productservice.productlist.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import se.edugrade.productservice.productlist.domain.ProductList;

import java.util.List;
import java.util.Optional;

public interface ProductListRepository extends JpaRepository<ProductList, String> {
    List<ProductList> findAllByOwnerSubjectOrderBySupplierAscIdAsc(String ownerSubject);
    Optional<ProductList> findByIdAndOwnerSubject(String id, String ownerSubject);
}

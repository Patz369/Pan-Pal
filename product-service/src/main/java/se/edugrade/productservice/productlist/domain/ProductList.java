package se.edugrade.productservice.productlist.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "product_list", indexes = @Index(name = "idx_product_list_owner", columnList = "owner_subject"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductList {
    @Id
    @Column(length = 36)
    private String id;
    @Column(name = "owner_subject", nullable = false)
    private String ownerSubject;
    @Column(nullable = false, length = 120)
    private String supplier;
    @Column(nullable = false, length = 120)
    private String category;

    public ProductList(String id, String ownerSubject, String supplier, String category) {
        this.id = id;
        this.ownerSubject = ownerSubject;
        update(supplier, category);
    }

    public void update(String supplier, String category) {
        this.supplier = supplier;
        this.category = category;
    }
}

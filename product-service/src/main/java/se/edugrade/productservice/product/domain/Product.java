package se.edugrade.productservice.product.domain;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(indexes = @Index(name = "idx_product_owner", columnList = "owner_subject"))
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "owner_subject")
    private String ownerSubject;
    @Column(name = "product_list_id", nullable = false, length = 36)
    private String productListId;
    private String articleName;
    private String articleNumber;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private ProductCategory productCategory;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UnitType unitType;
    private BigDecimal unitQuantity;
    private BigDecimal priceSEK;
    @Embedded
    private NutritionEstimate nutritionEstimate;
    @Column(columnDefinition = "TEXT")
    private String allergenDeclaration;

    //reserved for JPA
    public Product() {}

    //All args

    public Product(String articleName, String articleNumber, ProductCategory productCategory, UnitType unitType, BigDecimal unitQuantity, BigDecimal priceSEK) {
        this(articleName, articleNumber, productCategory, unitType, unitQuantity, priceSEK, null, null);
    }

    public Product(String articleName, String articleNumber, ProductCategory productCategory, UnitType unitType,
                   BigDecimal unitQuantity, BigDecimal priceSEK, NutritionEstimate nutritionEstimate,
                   String allergenDeclaration) {
        this.articleName = articleName;
        this.articleNumber = articleNumber;
        this.productCategory = productCategory;
        this.unitType = unitType;
        this.unitQuantity = unitQuantity;
        this.priceSEK = priceSEK;
        this.nutritionEstimate = nutritionEstimate;
        this.allergenDeclaration = allergenDeclaration;
    }

    public Long getId() {
        return id;
    }

    public void assignToOwner(String ownerSubject) {
        this.ownerSubject = ownerSubject;
    }

    public String getProductListId() {
        return productListId;
    }

    public void assignToProductList(String productListId) {
        this.productListId = productListId;
    }

    public String getArticleName() {
        return articleName;
    }

    public String getArticleNumber() {
        return articleNumber;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public UnitType getUnitType() {
        return unitType;
    }

    public BigDecimal getUnitQuantity() {
        return unitQuantity;
    }

    public BigDecimal getPriceSEK() {
        return priceSEK;
    }

    public NutritionEstimate getNutritionEstimate() {
        return nutritionEstimate;
    }

    public String getAllergenDeclaration() {
        return allergenDeclaration;
    }
}

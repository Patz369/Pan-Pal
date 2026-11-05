package se.edugrade.productservice.product;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String articleName;
    private String articleNumber;
    @Enumerated(EnumType.STRING)
    private ProductCategory productCategory;
    private BigDecimal bulkUnitKG;
    private BigDecimal priceSEK;

    //reserved for JPA
    public Product() {}

    //All args
    public Product(String articleName, String articleNumber, ProductCategory productCategory, BigDecimal bulkUnitKG, BigDecimal priceSEK) {
        this.articleName = articleName;
        this.articleNumber = articleNumber;
        this.productCategory = productCategory;
        this.bulkUnitKG = bulkUnitKG;
        this.priceSEK = priceSEK;
    }

    public Long getId() {
        return id;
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

    public BigDecimal getBulkUnitKG() {
        return bulkUnitKG;
    }

    public BigDecimal getPriceSEK() {
        return priceSEK;
    }
}

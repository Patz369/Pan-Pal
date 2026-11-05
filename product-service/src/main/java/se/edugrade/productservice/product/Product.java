package se.edugrade.productservice.product;
import java.math.BigDecimal;

public class Product {
    private String articleName;
    private String articleNumber;
    private ProductCategory productCategory;
    private BigDecimal bulkUnitKG;
    private BigDecimal priceSEK;

    //All args
    public Product(String articleName, String articleNumber, ProductCategory productCategory, BigDecimal bulkUnitKG, BigDecimal priceSEK) {
        this.articleName = articleName;
        this.articleNumber = articleNumber;
        this.productCategory = productCategory;
        this.bulkUnitKG = bulkUnitKG;
        this.priceSEK = priceSEK;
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

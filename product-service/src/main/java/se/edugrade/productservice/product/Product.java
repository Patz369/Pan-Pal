package se.edugrade.productservice.product;

public class Product {
    private String articleName;
    private String articleNumber;
    private ProductCategory productCategory;
    private double bulkUnitKG;
    private double priceSEK;

    //All args
    public Product(String articleName, String articleNumber, ProductCategory productCategory, double bulkUnitKG, double priceSEK) {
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

    public double getBulkUnitKG() {
        return bulkUnitKG;
    }

    public double getPriceSEK() {
        return priceSEK;
    }
}

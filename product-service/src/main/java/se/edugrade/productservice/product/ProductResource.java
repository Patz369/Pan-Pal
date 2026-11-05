package se.edugrade.productservice.product;

public record ProductResource(
        String articleName,
        String articleNumber,
        ProductCategory productCategory,
        double bulkUnitKG,
        double priceSEK
){
    public static ProductResource from (Product product) {
        return new ProductResource(
                product.getArticleNumber(),
                product.getArticleName(),
                product.getProductCategory(),
                product.getBulkUnitKG(),
                product.getPriceSEK()
        );
    }
}

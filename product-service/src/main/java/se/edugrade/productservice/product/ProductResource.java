package se.edugrade.productservice.product;

import java.math.BigDecimal;

public record ProductResource(
        String articleName,
        String articleNumber,
        ProductCategory productCategory,
        BigDecimal bulkUnitKG,
        BigDecimal priceSEK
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

package se.edugrade.productservice.product.web;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;

import java.math.BigDecimal;

public record ProductResource(
        String articleName,
        String articleNumber,
        String productCategory,
        String unit,
        BigDecimal unitQuantity,
        BigDecimal priceSEK
){
    public static ProductResource from (Product product) {
        return new ProductResource(
                product.getArticleName(),
                product.getArticleNumber(),
                product.getProductCategory().getDisplayName(),
                product.getUnitType().getAbbreviation(),
                product.getUnitQuantity(),
                product.getPriceSEK()
        );
    }
}

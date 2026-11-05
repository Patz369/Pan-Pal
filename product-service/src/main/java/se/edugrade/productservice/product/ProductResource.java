package se.edugrade.productservice.product;
import java.math.BigDecimal;

public record ProductResource(
        String articleName,
        String articleNumber,
        ProductCategory productCategory,
        UnitType unitType,
        BigDecimal unitQuantity,
        BigDecimal priceSEK
){
    public static ProductResource from (Product product) {
        return new ProductResource(
                product.getArticleName(),
                product.getArticleNumber(),
                product.getProductCategory(),
                product.getUnitType(),
                product.getUnitQuantity(),
                product.getPriceSEK()
        );
    }
}

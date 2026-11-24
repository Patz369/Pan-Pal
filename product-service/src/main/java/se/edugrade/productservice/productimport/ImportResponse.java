package se.edugrade.productservice.productimport;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImportResponse {
    private int importedProducts;
}

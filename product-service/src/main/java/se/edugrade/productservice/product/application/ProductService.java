package se.edugrade.productservice.product.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.edugrade.productservice.product.persistence.ProductRepository;
import se.edugrade.productservice.product.web.ProductResource;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<ProductResource> findAll() {
        return productRepository.findAll()
                .stream()
                .map(ProductResource::from)
                .toList();
    }
}

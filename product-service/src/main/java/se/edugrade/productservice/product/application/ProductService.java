package se.edugrade.productservice.product.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.edugrade.productservice.product.domain.Product;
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

    public List<ProductResource> search(String search) {
        if (search == null || search.isBlank()) {
            return findAll();
        }

        String term = search.trim();
        List<Product> matches = productRepository.findByArticleNumberIgnoreCase(term)
                .map(product -> List.of(product))
                .orElseGet(() -> productRepository.findByArticleNameContainingIgnoreCase(term));

        return matches.stream()
                .map(ProductResource::from)
                .toList();
    }
}

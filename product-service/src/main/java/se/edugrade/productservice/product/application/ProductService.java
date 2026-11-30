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

    public List<ProductResource> findAll(String ownerSubject) {
        return productRepository.findAllByOwnerSubject(ownerSubject)
                .stream()
                .map(ProductResource::from)
                .toList();
    }

    public List<ProductResource> search(String ownerSubject, String search) {
        if (search == null || search.isBlank()) {
            return findAll(ownerSubject);
        }

        String term = search.trim();
        List<Product> matches = productRepository.findByOwnerSubjectAndArticleNumberIgnoreCase(ownerSubject, term)
                .map(product -> List.of(product))
                .orElseGet(() -> productRepository.findByOwnerSubjectAndArticleNameContainingIgnoreCase(ownerSubject, term));

        return matches.stream()
                .map(ProductResource::from)
                .toList();
    }
}

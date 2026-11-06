package se.edugrade.productservice.product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

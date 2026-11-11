package se.edugrade.aiservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import se.edugrade.aiservice.dto.ProductDto;

import java.util.List;

@Component
public class ProductServiceClient {

    private final RestClient restClient;

    public ProductServiceClient(
            @Qualifier("productServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Hämtar avtalslistan från product-service.
     * GET {product-service.base-url}/api/products
     */
    public List<ProductDto> fetchProducts() {
        try {
            List<ProductDto> products = restClient.get()
                    .uri("/api/products")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            return products == null ? List.of() : products;

        } catch (RestClientException exception) {
            throw new ProductServiceException(
                    "Kunde inte hämta avtalslistan från product-service",
                    exception
            );
        }
    }
}

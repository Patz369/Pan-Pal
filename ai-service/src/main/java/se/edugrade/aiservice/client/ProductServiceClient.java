package se.edugrade.aiservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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
                    .headers(headers -> headers.setBearerAuth(currentAccessToken()))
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

    private String currentAccessToken() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt && jwt.isAuthenticated()) {
            return jwt.getToken().getTokenValue();
        }
        throw new AuthenticationCredentialsNotFoundException("An authenticated JWT is required for product-service");
    }
}

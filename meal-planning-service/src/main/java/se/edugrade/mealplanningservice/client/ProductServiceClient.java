package se.edugrade.mealplanningservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import se.edugrade.mealplanningservice.dto.ProductDto;
import se.edugrade.mealplanningservice.service.RecipeSaveException;

import java.net.http.HttpTimeoutException;
import java.net.SocketTimeoutException;
import java.util.List;

@Component
public class ProductServiceClient {
    private final RestClient restClient;

    public ProductServiceClient(@Qualifier("productServiceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public List<ProductDto> fetchProducts() {
        try {
            List<ProductDto> products = restClient.get().uri("/api/products").retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (products == null) {
                throw new RecipeSaveException(HttpStatus.BAD_GATEWAY, "INVALID_PRODUCT_DATA",
                        "Product-service returnerade ingen avtalslista. Receptet har inte sparats.");
            }
            return products;
        } catch (ResourceAccessException exception) {
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
                    throw new RecipeSaveException(HttpStatus.GATEWAY_TIMEOUT, "PRODUCT_SERVICE_TIMEOUT",
                            "Product-service svarade inte i tid. Receptet har inte sparats.");
                }
            }
            throw new RecipeSaveException(HttpStatus.SERVICE_UNAVAILABLE, "PRODUCT_SERVICE_UNAVAILABLE",
                    "Kunde inte nå product-service. Receptet har inte sparats.");
        } catch (RestClientException exception) {
            throw new RecipeSaveException(HttpStatus.BAD_GATEWAY, "PRODUCT_SERVICE_ERROR",
                    "Kunde inte läsa avtalsprodukterna från product-service. Receptet har inte sparats.");
        }
    }
}

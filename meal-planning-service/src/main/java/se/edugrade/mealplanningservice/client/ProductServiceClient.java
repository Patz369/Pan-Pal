package se.edugrade.mealplanningservice.client;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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
            List<ProductDto> products = requestProducts();
            if (products == null) {
                throw failure(HttpStatus.BAD_GATEWAY, "INVALID_PRODUCT_DATA",
                        "Product-service returnerade ingen avtalslista.");
            }
            if (products.isEmpty()) {
                throw new RecipeSaveException(HttpStatus.CONFLICT, "PRODUCT_LIST_REQUIRED",
                        "Ladda upp en avtalslista i Produktlista först.");
            }
            return products;
        } catch (ResourceAccessException exception) {
            throw isTimeout(exception)
                    ? failure(HttpStatus.GATEWAY_TIMEOUT, "PRODUCT_SERVICE_TIMEOUT",
                    "Product-service svarade inte i tid.")
                    : failure(HttpStatus.SERVICE_UNAVAILABLE, "PRODUCT_SERVICE_UNAVAILABLE",
                    "Kunde inte nå product-service.");
        } catch (RestClientException exception) {
            throw failure(HttpStatus.BAD_GATEWAY, "PRODUCT_SERVICE_ERROR",
                    "Kunde inte läsa avtalsprodukterna från product-service.");
        }
    }

    // Claude cleanup, för att göra det lättare för mig att koda in .headers() själv
    private List<ProductDto> requestProducts() {
        return restClient.get()
                .uri("/api/products")
                .headers(headers -> headers.setBearerAuth(currentAccessToken()))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
    }

    // uppdelad
    private static boolean isTimeout(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
                return true;
            }
        }
        return false;
    }

    // uppdelad
    private static RecipeSaveException failure(HttpStatus status, String code, String reason) {
        return new RecipeSaveException(status, code, reason + " Receptet har inte sparats.");
    }

    //hjälpmetod för att fetcha nuvarande token, samma form som ai-service använder exakt
    private String currentAccessToken() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt && jwt.isAuthenticated()) {
            return jwt.getToken().getTokenValue();
        }
        throw new AuthenticationCredentialsNotFoundException("An authenticated JWT is required for product-service");
    }
}

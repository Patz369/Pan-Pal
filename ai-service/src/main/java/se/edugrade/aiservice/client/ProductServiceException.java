package se.edugrade.aiservice.client;

/**
 * Kastas när ai-service inte kan hämta avtalslistan från product-service.
 */
public class ProductServiceException extends RuntimeException {

    public ProductServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

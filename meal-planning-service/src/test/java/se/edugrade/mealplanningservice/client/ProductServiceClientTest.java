package se.edugrade.mealplanningservice.client;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;
import se.edugrade.mealplanningservice.service.RecipeSaveException;
import java.io.IOException;
import java.net.http.HttpTimeoutException;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ProductServiceClientTest {
    private final RestClient.Builder builder = RestClient.builder().baseUrl("http://products");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final ProductServiceClient client = new ProductServiceClient(builder.build());

    //kopierad från ai-service testerna
    @BeforeEach
    void authenticate() {
        setToken("user-access-token");
    }

    //kopierad från ai-service testerna
    private void setToken(String value) {
        var jwt = Jwt.withTokenValue(value).header("alg", "RS256").subject("test-user").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));
    }

    //kopierad från ai-service testerna
    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void fetchesCatalogWithDecimalPriceAndPackageSize() {
        server.expect(requestTo("http://products/api/products")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [{"articleNumber":"AVT-1","articleName":"Mjölk","unit":"L",
                          "unitQuantity":10,"priceSEK":120.50,"productCategory":"MEJERI",
                          "nutritionEstimate":{"basis":"per_100_ml","energyKcal":47,"proteinG":3.5,
                                               "carbohydratesG":4.8,"fatG":0}}]
                        """, MediaType.APPLICATION_JSON));
        var products = client.fetchProducts();
        assertThat(products).hasSize(1);
        assertThat(products.getFirst().unit()).isEqualTo("L");
        assertThat(products.getFirst().unitQuantity()).isEqualByComparingTo("10");
        assertThat(products.getFirst().priceSEK()).isEqualByComparingTo("120.50");
        var nutrition = products.getFirst().nutritionEstimate();
        assertThat(nutrition.basis()).isEqualTo("per_100_ml");
        assertThat(nutrition.energyKcal()).isEqualByComparingTo("47");
        assertThat(nutrition.proteinG()).isEqualByComparingTo("3.5");
        assertThat(nutrition.carbohydratesG()).isEqualByComparingTo("4.8");
        assertThat(nutrition.fatG()).isEqualByComparingTo("0");
        server.verify();
    }

    @Test
    void recipeRequestsRequireAnUploadedCatalog() {
        server.expect(requestTo("http://products/api/products"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        assertThatThrownBy(client::fetchProducts).isInstanceOfSatisfying(RecipeSaveException.class, error -> {
            assertThat(error.getStatus()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(error.getCode()).isEqualTo("PRODUCT_LIST_REQUIRED");
            assertThat(error.getMessage()).contains("Ladda upp en avtalslista");
        });
        server.verify();
    }

    @Test
    void httpErrorBecomesBadGateway() {
        assertFailure(withServerError(), HttpStatus.BAD_GATEWAY);
    }

    @Test
    void connectionFailureBecomesServiceUnavailable() {
        assertFailure(request -> { throw new IOException("Connection refused"); }, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void timeoutBecomesGatewayTimeout() {
        assertFailure(request -> { throw new HttpTimeoutException("Timeout"); }, HttpStatus.GATEWAY_TIMEOUT);
    }

    @Test
    void absentBodyIsNotTreatedAsAnEmptyCatalog() {
        assertFailure(withNoContent(), HttpStatus.BAD_GATEWAY);
    }

    @Test
    void malformedBodyBecomesBadGateway() {
        assertFailure(withSuccess("not json", MediaType.APPLICATION_JSON), HttpStatus.BAD_GATEWAY);
    }

    private void assertFailure(ResponseCreator response, HttpStatus status) {
        server.expect(requestTo("http://products/api/products")).andRespond(response);
        assertThatThrownBy(client::fetchProducts).isInstanceOfSatisfying(RecipeSaveException.class, error -> {
            assertThat(error.getStatus()).isEqualTo(status);
            assertThat(error.getMessage()).contains("Receptet har inte sparats");
        });
        server.verify();
    }
}

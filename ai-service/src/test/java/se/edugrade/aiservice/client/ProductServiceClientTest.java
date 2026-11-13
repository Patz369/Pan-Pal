package se.edugrade.aiservice.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import se.edugrade.aiservice.dto.ProductDto;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProductServiceClientTest {

    @BeforeEach
    void authenticate() {
        setToken("user-access-token");
    }

    private void setToken(String value) {
        var jwt = Jwt.withTokenValue(value).header("alg", "RS256").subject("test-user").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, java.util.List.of()));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }


    @Test
    void fetchProducts_returnsProductsFromProductService() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://product-service");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ProductServiceClient client = new ProductServiceClient(builder.build());

        server.expect(requestTo("http://product-service/api/products"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer user-access-token"))
                .andRespond(withSuccess("""
                        [{
                          "articleName": "Kycklingfilé",
                          "articleNumber": "AVT-0100",
                          "productCategory": "KYCKLING",
                          "unitType": "KILOGRAM",
                          "unitQuantity": 10,
                          "priceSEK": 1290.00
                        }]
                        """, MediaType.APPLICATION_JSON));

        List<ProductDto> products = client.fetchProducts();

        assertThat(products).hasSize(1);
        assertThat(products.get(0).articleName()).isEqualTo("Kycklingfilé");
        assertThat(products.get(0).articleNumber()).isEqualTo("AVT-0100");
        assertThat(products.get(0).productCategory()).isEqualTo("KYCKLING");
        assertThat(products.get(0).unitType()).isEqualTo("KILOGRAM");
        server.verify();
    }

    @Test
    void fetchProducts_usesCurrentTokenForEachRequest() {
        var builder = RestClient.builder().baseUrl("http://product-service");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new ProductServiceClient(builder.build());
        for (String token : List.of("first-user", "second-user")) {
            server.expect(requestTo("http://product-service/api/products"))
                    .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        }
        setToken("first-user");
        client.fetchProducts();
        setToken("second-user");
        client.fetchProducts();
        server.verify();
    }

    @Test
    void fetchProducts_withoutJwtDoesNotSendRequest() {
        var builder = RestClient.builder().baseUrl("http://product-service");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new ProductServiceClient(builder.build());
        SecurityContextHolder.clearContext();
        assertThatThrownBy(client::fetchProducts)
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
        server.verify();
    }

    @Test
    void fetchProducts_throwsProductServiceExceptionWhenProductServiceFails() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://product-service");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        ProductServiceClient client = new ProductServiceClient(builder.build());

        server.expect(requestTo("http://product-service/api/products"))
                .andRespond(withServerError());

        assertThatThrownBy(client::fetchProducts)
                .isInstanceOf(ProductServiceException.class)
                .hasMessageContaining("product-service");
        server.verify();
    }
}

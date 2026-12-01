package se.edugrade.mealplanningservice.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class AiServiceClientTest {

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


    private static final String BASE_URL = "http://ai-service";

    @Test
    @DisplayName("Receptförslaget från ai-service tas emot och omvandlas till Java-objekt")
    void generateRecipe_returnsRecipeFromAiService() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);

        server.expect(requestTo(BASE_URL + "/api/ai/recipes"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer user-access-token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.message").value("köttfärssås\nAntal portioner: 8\nSvarsspråk: svenska"))
                .andExpect(jsonPath("$.preferences").isEmpty())
                .andRespond(withSuccess("""
                        {
                          "name": "Köttfärssås",
                          "portions": 8,
                          "instructions": "1. Bryn färsen.",
                          "ingredients": [
                            { "articleNumber": "AVT-0001", "articleName": "Nötfärs 10 %, kyld", "amount": 2.5, "unit": "kg" }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        var result = client.generateRecipe("köttfärssås", 8);

        assertThat(result.name()).isEqualTo("Köttfärssås");
        assertThat(result.portions()).isEqualTo(8);
        assertThat(result.instructions()).isEqualTo("1. Bryn färsen.");
        assertThat(result.ingredients()).hasSize(1);
        assertThat(result.ingredients().getFirst().articleNumber()).isEqualTo("AVT-0001");
        assertThat(result.ingredients().getFirst().articleName()).isEqualTo("Nötfärs 10 %, kyld");
        assertThat(result.ingredients().getFirst().amount()).isEqualByComparingTo("2.5");
        assertThat(result.ingredients().getFirst().unit()).isEqualTo("kg");
        server.verify();
    }

    @Test
    @DisplayName("Kostpreferenserna skickas både i meddelandet och som eget fält")
    void generateRecipe_sendsPreferencesAsOwnField() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);

        server.expect(requestTo(BASE_URL + "/api/ai/recipes"))
                .andExpect(jsonPath("$.message").value(
                        "Gryta\nKostpreferenser: vegansk, glutenfri\nAntal portioner: 4\nSvarsspråk: svenska"))
                .andExpect(jsonPath("$.preferences[0]").value("vegansk"))
                .andExpect(jsonPath("$.preferences[1]").value("glutenfri"))
                .andRespond(withSuccess("""
                        {"name":"Gryta","portions":4,"instructions":"Koka.","ingredients":[]}
                        """, MediaType.APPLICATION_JSON));

        client.generateRecipe("Gryta", java.util.List.of("vegansk", "glutenfri"), 4);

        server.verify();
    }

    @Test
    void generateRecipe_usesCurrentTokenForEachRequest() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);
        for (String token : java.util.List.of("first-user", "second-user")) {
            server.expect(requestTo(BASE_URL + "/api/ai/recipes"))
                    .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                    .andRespond(withSuccess("""
                            {"name":"Test recipe","portions":2,"ingredients":[]}
                            """, MediaType.APPLICATION_JSON));
        }
        setToken("first-user");
        client.generateRecipe("test", 2);
        setToken("second-user");
        client.generateRecipe("test", 2);
        server.verify();
    }

    @Test
    void generateRecipe_withoutJwtDoesNotSendRequest() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);
        SecurityContextHolder.clearContext();
        assertThatThrownBy(() -> client.generateRecipe("test", 2))
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
        server.verify();
    }

    @Test
    @DisplayName("Fel från ai-service ger ett undantag")
    void generateRecipe_server_throws() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);

        server.expect(requestTo(BASE_URL + "/api/ai/recipes"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.generateRecipe("köttfärssås", 8))
                .isInstanceOf(HttpServerErrorException.class);
    }
}

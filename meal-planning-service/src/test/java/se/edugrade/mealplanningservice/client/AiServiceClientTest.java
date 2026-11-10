package se.edugrade.mealplanningservice.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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

    private static final String BASE_URL = "http://ai-service";

    @Test
    @DisplayName("Receptförslaget från ai-service tas emot och omvandlas till Java-objekt")
    void generateRecipe_returnsRecipeFromAiService() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);

        server.expect(requestTo(BASE_URL + "/api/ai/recipe"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.preferences").value("köttfärssås"))
                .andExpect(jsonPath("$.portions").value(8))
                .andRespond(withSuccess("""
                        {
                          "name": "Köttfärssås",
                          "portions": 8,
                          "ingredients": [
                            { "articleNumber": "AVT-0001", "amount": 2.5 }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        var result = client.generateRecipe("köttfärssås", 8);

        assertThat(result.name()).isEqualTo("Köttfärssås");
        assertThat(result.portions()).isEqualTo(8);
        assertThat(result.ingredients()).hasSize(1);
        assertThat(result.ingredients().getFirst().articleNumber()).isEqualTo("AVT-0001");
        assertThat(result.ingredients().getFirst().amount()).isEqualByComparingTo("2.5");
        server.verify();
    }

    @Test
    @DisplayName("Fel från ai-service ger ett undantag")
    void generateRecipe_server_throws() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new AiServiceClient(builder, BASE_URL);

        server.expect(requestTo(BASE_URL + "/api/ai/recipe"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.generateRecipe("köttfärssås", 8))
                .isInstanceOf(HttpServerErrorException.class);
    }
}

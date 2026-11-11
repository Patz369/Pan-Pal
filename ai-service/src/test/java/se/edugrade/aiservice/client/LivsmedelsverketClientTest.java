package se.edugrade.aiservice.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import se.edugrade.aiservice.dto.LivsmedelsverketFoodDto;
import se.edugrade.aiservice.dto.LivsmedelsverketNutritionDto;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class LivsmedelsverketClientTest {

    private MockRestServiceServer server;
    private LivsmedelsverketClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://livsmedelsverket");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new LivsmedelsverketClient(builder.build());
    }

    @Test
    @DisplayName("fetchFoods returns foods from the Livsmedelsverket API")
    void fetchFoods_returnsFoods() {
        server.expect(requestTo(
                        "http://livsmedelsverket/api/v1/livsmedel?offset=0&limit=3000&sprak=1"))
                .andRespond(withSuccess("""
                        {
                          "_meta": {
                            "totalRecords": 2,
                            "offset": 0,
                            "limit": 3000,
                            "count": 2
                          },
                          "livsmedel": [
                            { "nummer": 845, "namn": "Pasta kokt u. salt" },
                            { "nummer": 2189, "namn": "Rapsolja" }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        List<LivsmedelsverketFoodDto> foods = client.fetchFoods();

        assertThat(foods).hasSize(2);
        assertThat(foods.get(0).nummer()).isEqualTo(845);
        assertThat(foods.get(0).namn()).isEqualTo("Pasta kokt u. salt");
        server.verify();
    }

    @Test
    @DisplayName("fetchNutrition returns nutrition values for a food number")
    void fetchNutrition_returnsValues() {
        server.expect(requestTo(
                        "http://livsmedelsverket/api/v1/livsmedel/845/naringsvarden?sprak=1"))
                .andRespond(withSuccess("""
                        [
                          {
                            "namn": "Energi (kcal)",
                            "euroFIRkod": "ENERC",
                            "varde": 96,
                            "enhet": "kcal",
                            "viktGram": 100
                          },
                          {
                            "namn": "Protein",
                            "euroFIRkod": "PROT",
                            "varde": 3.3,
                            "enhet": "g",
                            "viktGram": 100
                          }
                        ]
                        """, MediaType.APPLICATION_JSON));

        List<LivsmedelsverketNutritionDto> values = client.fetchNutrition(845);

        assertThat(values).hasSize(2);
        assertThat(values.get(0).euroFIRkod()).isEqualTo("ENERC");
        assertThat(values.get(0).varde()).isEqualByComparingTo("96");
        assertThat(values.get(1).euroFIRkod()).isEqualTo("PROT");
        server.verify();
    }
}

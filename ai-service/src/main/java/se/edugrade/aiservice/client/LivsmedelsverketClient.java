package se.edugrade.aiservice.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import se.edugrade.aiservice.dto.LivsmedelsverketFoodDto;
import se.edugrade.aiservice.dto.LivsmedelsverketFoodPageDto;
import se.edugrade.aiservice.dto.LivsmedelsverketNutritionDto;

import java.util.List;

@Component
public class LivsmedelsverketClient {

    private final RestClient restClient;

    private volatile List<LivsmedelsverketFoodDto> cachedFoods;

    public LivsmedelsverketClient(
            @Qualifier("livsmedelsverketRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Hämtar hela livsmedelslistan en gång och cachar den i minnet.
     */
    public List<LivsmedelsverketFoodDto> fetchFoods() {
        List<LivsmedelsverketFoodDto> foods = cachedFoods;
        if (foods != null) {
            return foods;
        }

        synchronized (this) {
            if (cachedFoods == null) {
                LivsmedelsverketFoodPageDto page = restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/api/v1/livsmedel")
                                .queryParam("offset", 0)
                                .queryParam("limit", 3000)
                                .queryParam("sprak", 1)
                                .build())
                        .retrieve()
                        .body(LivsmedelsverketFoodPageDto.class);

                cachedFoods = page == null || page.livsmedel() == null
                        ? List.of()
                        : List.copyOf(page.livsmedel());
            }

            return cachedFoods;
        }
    }

    /**
     * Hämtar näringsvärden för ett specifikt livsmedelsnummer.
     */
    public List<LivsmedelsverketNutritionDto> fetchNutrition(int foodNumber) {
        List<LivsmedelsverketNutritionDto> values = restClient.get()
                .uri("/api/v1/livsmedel/{nummer}/naringsvarden?sprak=1", foodNumber)
                .retrieve()
                .body(new ParameterizedTypeReference<List<LivsmedelsverketNutritionDto>>() {
                });

        return values == null ? List.of() : values;
    }
}

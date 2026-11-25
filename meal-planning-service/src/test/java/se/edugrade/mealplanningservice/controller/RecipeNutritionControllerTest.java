package se.edugrade.mealplanningservice.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.mealplanningservice.client.ProductServiceClient;
import se.edugrade.mealplanningservice.config.SecurityConfig;
import se.edugrade.mealplanningservice.dto.ProductDto;
import se.edugrade.mealplanningservice.dto.ProductDto.NutritionEstimate;
import se.edugrade.mealplanningservice.service.RecipeNutritionService;
import se.edugrade.mealplanningservice.service.RecipeSaveException;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecipeNutritionController.class)
@Import({SecurityConfig.class, RecipeNutritionService.class})
class RecipeNutritionControllerTest {
    private static final String PATH = "/api/recipes/nutrition-estimate";
    private static final String REQUEST = """
            {"name":"Gryta","portions":2,"instructions":"Låt grytan koka.",
             "ingredients":[{"articleNumber":"AVT-1","articleName":"Produkt","amount":0.5,"unit":"kg"}]}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductServiceClient products;

    @Test
    void estimatesKgLitresAndPiecesFromRecipeAmounts() throws Exception {
        when(products.fetchProducts()).thenReturn(List.of(
                product("AVT-1", "kg", "per_100_g", "20", "1", "2", "0"),
                product("AVT-2", "L", "per_100_ml", "100", "3", "4", "5"),
                product("AVT-3", "st", "per_piece", "64", "6", "0", "4")));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"portions":2,"ingredients":[
                          {"articleNumber":"AVT-1","amount":0.5,"unit":"kg"},
                          {"articleNumber":"AVT-2","amount":0.25,"unit":"L"},
                          {"articleNumber":"AVT-3","amount":3,"unit":"st"}]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETE"))
                .andExpect(jsonPath("$.perPortion.energyKcal.value").value(271))
                .andExpect(jsonPath("$.perPortion.proteinG.value").value(15.3))
                .andExpect(jsonPath("$.perPortion.carbohydratesG.value").value(10.0))
                .andExpect(jsonPath("$.perPortion.fatG.value").value(12.3))
                .andExpect(jsonPath("$.perPortion.fatG.complete").value(true))
                .andExpect(jsonPath("$.ingredientIssues").isEmpty());
        verify(products).fetchProducts();
    }

    @Test
    void missingProteinDoesNotBlockOtherNutrientsAndZeroCounts() throws Exception {
        when(products.fetchProducts()).thenReturn(List.of(product("AVT-1", "kg", "per_100_g", "30", null, "0", "2")));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIAL"))
                .andExpect(jsonPath("$.perPortion.energyKcal.value").value(75))
                .andExpect(jsonPath("$.perPortion.energyKcal.complete").value(true))
                .andExpect(jsonPath("$.perPortion.proteinG.value").value(nullValue()))
                .andExpect(jsonPath("$.perPortion.proteinG.complete").value(false))
                .andExpect(jsonPath("$.perPortion.carbohydratesG.value").value(0.0))
                .andExpect(jsonPath("$.perPortion.carbohydratesG.complete").value(true))
                .andExpect(jsonPath("$.perPortion.fatG.value").value(5.0))
                .andExpect(jsonPath("$.ingredientIssues[0].reason").value("MISSING_NUTRIENT_VALUES"))
                .andExpect(jsonPath("$.ingredientIssues[0].missingNutrients[0]").value("proteinG"));
    }

    @Test
    void reportsExcludedRowsAndKeepsKnownSubtotals() throws Exception {
        when(products.fetchProducts()).thenReturn(List.of(
                product("AVT-1", "kg", "per_100_g", "30", "2", "0", "2"),
                product("AVT-2", "L", "per_100_g", "80", "0", "0", "8"),
                new ProductDto("AVT-3", "Produkt", "st", BigDecimal.ONE, BigDecimal.ONE)));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"portions":2,"ingredients":[
                          {"articleNumber":"AVT-1","amount":0.5,"unit":"kg"},
                          {"articleNumber":"AVT-2","amount":1,"unit":"L"},
                          {"articleNumber":"AVT-3","amount":1,"unit":"st"},
                          {"articleNumber":"AVT-4","amount":1,"unit":"kg"},
                          {"articleNumber":"AVT-1","amount":1,"unit":"st"}]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIAL"))
                .andExpect(jsonPath("$.perPortion.energyKcal.value").value(75))
                .andExpect(jsonPath("$.perPortion.energyKcal.complete").value(false))
                .andExpect(jsonPath("$.ingredientIssues[0].ingredientNumber").value(2))
                .andExpect(jsonPath("$.ingredientIssues[0].articleNumber").value("AVT-2"))
                .andExpect(jsonPath("$.ingredientIssues[0].reason").value("INCOMPATIBLE_BASIS"))
                .andExpect(jsonPath("$.ingredientIssues[0].missingNutrients.length()").value(4))
                .andExpect(jsonPath("$.ingredientIssues[1].reason").value("MISSING_NUTRITION_ESTIMATE"))
                .andExpect(jsonPath("$.ingredientIssues[2].reason").value("UNKNOWN_ARTICLE"))
                .andExpect(jsonPath("$.ingredientIssues[3].reason").value("UNIT_MISMATCH"));
    }

    @Test
    void noUsableValuesGivesUnavailable() throws Exception {
        when(products.fetchProducts()).thenReturn(List.of(
                new ProductDto("AVT-1", "Produkt", "kg", BigDecimal.ONE, BigDecimal.ONE)));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNAVAILABLE"))
                .andExpect(jsonPath("$.perPortion.energyKcal.value").value(nullValue()))
                .andExpect(jsonPath("$.perPortion.energyKcal.complete").value(false));
    }

    @Test
    void returnsConflictWhenNoProductListHasBeenUploaded() throws Exception {
        when(products.fetchProducts()).thenThrow(new RecipeSaveException(HttpStatus.CONFLICT,
                "PRODUCT_LIST_REQUIRED", "Ladda upp en avtalslista i Produktlista först."));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PRODUCT_LIST_REQUIRED"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"ingredients\":[{\"articleNumber\":\"AVT-1\",\"amount\":1,\"unit\":\"kg\"}]}",
            "{\"portions\":1.5,\"ingredients\":[{\"articleNumber\":\"AVT-1\",\"amount\":1,\"unit\":\"kg\"}]}",
            "{\"portions\":2,\"ingredients\":[]}",
            "{\"portions\":2,\"ingredients\":[null]}",
            "{\"portions\":2,\"ingredients\":[{\"amount\":1,\"unit\":\"kg\"}]}",
            "{\"portions\":2,\"ingredients\":[{\"articleNumber\":\"AVT-1\",\"amount\":-1,\"unit\":\"kg\"}]}",
            "{\"portions\":2,\"ingredients\":[{\"articleNumber\":\"AVT-1\",\"amount\":1,\"unit\":\"ml\"}]}"
    })
    void invalidInputUsesValidationError(String request) throws Exception {
        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(products);
    }

    @Test
    void usesMatchingProductNameAndReportsReusedArticleNumber() throws Exception {
        when(products.fetchProducts()).thenReturn(List.of(
                product("AVT-1", "kg", "per_100_g", "100", "8", "5", "0"),
                product("AVT-2", "kg", "per_100_g", "400", "99", "99", "99")));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"portions":2,"ingredients":[
                          {"articleNumber":"AVT-1","articleName":"Produkt","amount":0.5,"unit":"kg"},
                          {"articleNumber":"AVT-2","articleName":"Tidigare produkt","amount":1,"unit":"kg"}]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIAL"))
                .andExpect(jsonPath("$.perPortion.energyKcal.value").value(250))
                .andExpect(jsonPath("$.perPortion.proteinG.value").value(20.0))
                .andExpect(jsonPath("$.perPortion.energyKcal.complete").value(false))
                .andExpect(jsonPath("$.ingredientIssues.length()").value(1))
                .andExpect(jsonPath("$.ingredientIssues[0].ingredientNumber").value(2))
                .andExpect(jsonPath("$.ingredientIssues[0].reason").value("ARTICLE_NAME_MISMATCH"));
    }

    @Test
    void ignoresLegacyZeroAmountWithoutMakingOtherValuesIncomplete() throws Exception {
        when(products.fetchProducts()).thenReturn(List.of(
                product("AVT-1", "kg", "per_100_g", "100", "8", "5", "0")));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"portions":2,"ingredients":[
                          {"articleNumber":"AVT-BORTTAGEN","articleName":"Gammal vara","amount":0,"unit":"kg"},
                          {"articleNumber":"AVT-1","articleName":"Produkt","amount":0.5,"unit":"kg"}]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETE"))
                .andExpect(jsonPath("$.perPortion.energyKcal.value").value(250))
                .andExpect(jsonPath("$.perPortion.fatG.value").value(0.0))
                .andExpect(jsonPath("$.ingredientIssues").isEmpty());
    }

    @Test
    void invalidJsonUsesCommonErrorCode() throws Exception {
        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_JSON"));
        verifyNoInteractions(products);
    }

    @Test
    void productServiceFailureKeepsCommonErrorCode() throws Exception {
        when(products.fetchProducts()).thenThrow(new RecipeSaveException(HttpStatus.GATEWAY_TIMEOUT,
                "PRODUCT_SERVICE_TIMEOUT", "Product-service svarade inte i tid."));

        mvc.perform(post(PATH).with(jwt()).contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.code").value("PRODUCT_SERVICE_TIMEOUT"));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(products);
    }

    private static ProductDto product(String article, String unit, String basis, String kcal, String protein,
                                      String carbs, String fat) {
        return new ProductDto(article, "Produkt", unit, new BigDecimal("99"), BigDecimal.ONE,
                new NutritionEstimate(basis, new BigDecimal(kcal), protein == null ? null : new BigDecimal(protein),
                        new BigDecimal(carbs), new BigDecimal(fat)));
    }
}

package se.edugrade.mealplanningservice.controller;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.mealplanningservice.config.SecurityConfig;
import se.edugrade.mealplanningservice.dto.RecipeResponse;
import se.edugrade.mealplanningservice.service.RecipeSaveException;
import se.edugrade.mealplanningservice.service.RecipeService;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
@Import(SecurityConfig.class)
class RecipeControllerTest {

    private static final String VALID_RECIPE = """
            {
              "name": "Kycklinggryta",
              "portions": 4,
              "instructions": "Bryn kycklingen och låt den puttra.",
              "ingredients": [
                {
                  "articleNumber": "AVT-0001",
                  "articleName": "Kycklingfilé",
                  "amount": 0.5,
                  "unit": "kg"
                }
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @Test
    void saveRecipe_returnsCreatedAndCallsService() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .with(jwt().jwt(token -> token.subject("Anna")))
                        .header("Origin", "http://localhost:5173")
                        .contentType("application/json")
                        .content(VALID_RECIPE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        verify(recipeService).saveRecipe(any(), eq("Anna"));
    }

    @Test
    void saveRecipe_withoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .contentType("application/json")
                        .content(VALID_RECIPE))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recipeService);
    }

    @Test
    void preflight_allowsFrontendPostWithContentType() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("POST")))
                .andExpect(header().string("Access-Control-Allow-Headers", "content-type"));

        verifyNoInteractions(recipeService);
    }

    @Test
    void preflight_allowsAuthorizationHeaderFromFrontend() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization, content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Headers", containsString("authorization")));

        verifyNoInteractions(recipeService);
    }

    @Test
    void preflight_rejectsOtherOrigin() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5174")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));

        verifyNoInteractions(recipeService);
    }

    @Test
    void preflight_doesNotGrantCorsForUnlistedMethod() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "TRACE"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Methods"));

        verifyNoInteractions(recipeService);
    }

    @Test
    void preflight_rejectsUnneededHeader() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "X-Custom-Header"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));

        verifyNoInteractions(recipeService);
    }

    @Test
    void invalidRequestIsRejectedBeforeServiceCall() throws Exception {
        mockMvc.perform(post("/api/recipes")
                        .with(jwt())
                        .contentType("application/json")
                        .content("""
                                {"name":"Gryta","portions":0,"instructions":"Koka.",
                                 "ingredients":[{"articleNumber":"AVT-1","articleName":"Färs","unit":"kg"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        verifyNoInteractions(recipeService);
    }

    @Test
    void productErrorsHaveReadableDetailsAndCorsHeaders() throws Exception {
        for (HttpStatus errorStatus : new HttpStatus[]{HttpStatus.UNPROCESSABLE_ENTITY, HttpStatus.SERVICE_UNAVAILABLE}) {
            doThrow(new RecipeSaveException(errorStatus,
                    "PRODUCT_ERROR", "Produktuppgifterna kunde inte verifieras. Receptet har inte sparats."))
                    .when(recipeService).saveRecipe(any(), any());

            mockMvc.perform(post("/api/recipes")
                            .with(jwt())
                            .header("Origin", "http://localhost:5173")
                            .contentType("application/json")
                            .content("""
                                    {"name":"Gryta","portions":4,"instructions":"Koka.",
                                     "ingredients":[{"articleNumber":"AVT-1","articleName":"Färs","amount":0.5,"unit":"kg"}]}
                                    """))
                    .andExpect(status().is(errorStatus.value()))
                    .andExpect(jsonPath("$.code").value("PRODUCT_ERROR"))
                    .andExpect(jsonPath("$.detail").value("Produktuppgifterna kunde inte verifieras. Receptet har inte sparats."))
                    .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        }
    }

    @Test
    @DisplayName("GET /api/recipes returnerar 200 med sparade recept")
    void getSavedRecipes_returns200() throws Exception {
        var response = new RecipeResponse(1L, "Gryta", 4, "Bryn färsen.",
                new BigDecimal("52.00"), new BigDecimal("13.00"), List.of());
        when(recipeService.getSavedRecipes("Anna")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/recipes").with(jwt().jwt(token -> token.subject("Anna"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Gryta"))
                .andExpect(jsonPath("$[0].totalCost").value(52.00));
    }

    @Test
    @DisplayName("GET /api/recipes hämtar bara den inloggade användarens recept")
    void getSavedRecipes_usesUserFromToken() throws Exception {
        mockMvc.perform(get("/api/recipes").with(jwt().jwt(token -> token.subject("Eric"))))
                .andExpect(status().isOk());

        verify(recipeService).getSavedRecipes("Eric");
    }

    @Test
    @DisplayName("GET /api/recipes utan inloggning returnerar 401")
    void getSavedRecipes_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recipeService);
    }

    @Test
    @DisplayName("GET /api/recipes?search= returnerar 200 med matchande recept")
    void searchSavedRecipes_returns200() throws Exception {
        var response = new RecipeResponse(1L, "Kycklinggryta", 4, "Stek kycklingen.",
                new BigDecimal("52.00"), new BigDecimal("13.00"), List.of());
        when(recipeService.searchSavedRecipes("Anna", "gryta")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/recipes").param("search", "gryta")
                        .with(jwt().jwt(token -> token.subject("Anna"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Kycklinggryta"));
    }

    @Test
    @DisplayName("GET /api/recipes?search= utan inloggning returnerar 401")
    void searchSavedRecipes_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/recipes").param("search", "gryta"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recipeService);
    }

    @Test
    @DisplayName("DELETE /api/recipes/{id} returnerar 204 och skickar inloggad användare vidare")
    void deleteRecipe_returns204ForOwner() throws Exception {
        mockMvc.perform(delete("/api/recipes/42").with(jwt().jwt(token -> token.subject("Anna"))))
                .andExpect(status().isNoContent());

        verify(recipeService).deleteSavedRecipe(42L, "Anna");
    }

    @Test
    @DisplayName("DELETE /api/recipes/{id} returnerar 404 när receptet saknas eller tillhör någon annan")
    void deleteRecipe_returns404WhenNotFoundOrNotOwner() throws Exception {
        doThrow(new RecipeSaveException(HttpStatus.NOT_FOUND, "RECIPE_NOT_FOUND", "Recept finns ej"))
                .when(recipeService).deleteSavedRecipe(42L, "Anna");

        mockMvc.perform(delete("/api/recipes/42").with(jwt().jwt(token -> token.subject("Anna"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_FOUND"));
    }

    @Test
    @DisplayName("DELETE /api/recipes/{id} utan inloggning returnerar 401")
    void deleteRecipe_withoutToken_returns401() throws Exception {
        mockMvc.perform(delete("/api/recipes/42"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(recipeService);
    }

    @Test
    @DisplayName("PUT /api/recipes/{id} returnerar 200 med det ändrade receptet")
    void updateRecipe_existingRecipe_returns200() throws Exception {
        var response = new RecipeResponse(42L, "Kycklinggryta", 4, "Bryn kycklingen.",
                new BigDecimal("52.00"), new BigDecimal("13.00"), List.of());
        when(recipeService.updateRecipe(eq(42L), any(), eq("Anna"))).thenReturn(response);

        mockMvc.perform(put("/api/recipes/42")
                        .with(jwt().jwt(token -> token.subject("Anna")))
                        .contentType("application/json")
                        .content(VALID_RECIPE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kycklinggryta"));
    }

    @Test
    @DisplayName("PUT /api/recipes/{id} returnerar 404 när receptet saknas")
    void updateRecipe_nonExistent_returns404() throws Exception {
        when(recipeService.updateRecipe(eq(42L), any(), eq("Anna")))
                .thenThrow(new RecipeSaveException(HttpStatus.NOT_FOUND, "RECIPE_NOT_FOUND", "Recept finns ej"));

        mockMvc.perform(put("/api/recipes/42")
                        .with(jwt().jwt(token -> token.subject("Anna")))
                        .contentType("application/json")
                        .content(VALID_RECIPE))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/recipes/{id} utan inloggning returnerar 401")
    void updateRecipe_withoutToken_returns401() throws Exception {
        mockMvc.perform(put("/api/recipes/42")
                        .contentType("application/json")
                        .content(VALID_RECIPE))
                .andExpect(status().isUnauthorized());
    }
}

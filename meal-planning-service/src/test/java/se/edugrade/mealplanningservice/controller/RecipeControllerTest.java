package se.edugrade.mealplanningservice.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.mealplanningservice.service.RecipeService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.springframework.http.HttpStatus;
import se.edugrade.mealplanningservice.service.RecipeSaveException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @Test
    void saveRecipe_returnsCreatedAndCallsService() throws Exception {
        String requestBody = """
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

        mockMvc.perform(post("/api/recipes")
                    .header("Origin", "http://localhost:5173")
                    .contentType("application/json")
                    .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        verify(recipeService).saveRecipe(any());
    }

    @Test
    void preflight_allowsFrontendPostWithContentType() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Methods", "POST,OPTIONS"))
                .andExpect(header().string("Access-Control-Allow-Headers", "content-type"));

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
    void preflight_doesNotGrantCorsForOtherMethod() throws Exception {
        mockMvc.perform(options("/api/recipes")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "DELETE"))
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
        mockMvc.perform(post("/api/recipes").contentType("application/json")
                        .content("""
                                {"name":"Gryta","portions":0,"instructions":"Koka.",
                                 "ingredients":[{"articleNumber":"AVT-1","articleName":"Färs","unit":"kg"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
        verifyNoInteractions(recipeService);
    }

    @Test
    void productErrorsHaveReadableDetailsAndCorsHeaders() throws Exception {
        for (HttpStatus errorStatus : new HttpStatus[]{HttpStatus.UNPROCESSABLE_ENTITY, HttpStatus.SERVICE_UNAVAILABLE}) {
            doThrow(new RecipeSaveException(errorStatus,
                    "PRODUCT_ERROR", "Produktuppgifterna kunde inte verifieras. Receptet har inte sparats."))
                    .when(recipeService).saveRecipe(any());
            mockMvc.perform(post("/api/recipes").header("Origin", "http://localhost:5173")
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
}

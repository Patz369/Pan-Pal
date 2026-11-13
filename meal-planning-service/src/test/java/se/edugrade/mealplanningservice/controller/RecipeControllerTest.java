package se.edugrade.mealplanningservice.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.mealplanningservice.service.RecipeService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
                      "unit": "kg",
                      "packageSize": 2.5,
                      "packagePrice": 200.00
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/recipes")
                    .contentType("application/json")
                    .content(requestBody))
                .andExpect(status().isCreated());

        verify(recipeService).saveRecipe(any());
    }
}

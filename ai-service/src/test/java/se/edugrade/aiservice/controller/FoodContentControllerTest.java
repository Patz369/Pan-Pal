package se.edugrade.aiservice.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.aiservice.client.SpoonacularClient;
import se.edugrade.aiservice.config.SecurityConfig;
import se.edugrade.aiservice.dto.FoodTextResponse;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FoodContentController.class)
@Import(SecurityConfig.class)
class FoodContentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpoonacularClient spoonacularClient;

    @ParameterizedTest
    @CsvSource({"/api/food/trivia, Matfakta", "/api/food/jokes, Ett skämt"})
    void returnsLiveContentWithoutCaching(String path, String text) throws Exception {
        when(spoonacularClient.randomTrivia()).thenReturn(new FoodTextResponse("Matfakta"));
        when(spoonacularClient.randomJoke()).thenReturn(new FoodTextResponse("Ett skämt"));

        mockMvc.perform(get(path).with(jwt()))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.text").value(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/food/trivia", "/api/food/jokes"})
    void requiresAuthentication(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
        verifyNoInteractions(spoonacularClient);
    }
}

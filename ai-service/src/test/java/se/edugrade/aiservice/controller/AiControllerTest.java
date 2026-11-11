package se.edugrade.aiservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.service.AiService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiService aiService;

    @Test
    @DisplayName("POST /api/ai/recipes returns a readable response for the frontend")
    void recipes_returnsReadableChatResponse() throws Exception {
        when(aiService.generateRecipesChat(any()))
                .thenReturn(new ChatResponse(
                        "Köttfärssås (4 portioner)\nIngredienser:\n- AVT-0001: 0.5",
                        "test-model"
                ));

        mockMvc.perform(post("/api/ai/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Ge mig ett recept på köttfärssås"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response")
                        .value("Köttfärssås (4 portioner)\nIngredienser:\n- AVT-0001: 0.5"))
                .andExpect(jsonPath("$.model").value("test-model"));
    }

    @Test
    @DisplayName("POST /api/ai/recipes returns 400 when the message is blank")
    void recipes_blankMessage_returns400() throws Exception {
        mockMvc.perform(post("/api/ai/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}

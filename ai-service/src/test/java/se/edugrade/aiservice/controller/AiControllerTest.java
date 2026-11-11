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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.client.ProductServiceException;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.service.AiService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    @MockitoBean
    private ProductServiceClient productServiceClient;

    @Test
    void contracts_returnsTheListFromProductService() throws Exception {
        when(productServiceClient.fetchProducts()).thenReturn(List.of(
                new ProductDto(
                        "Kycklingfilé",
                        "AVT-0100",
                        "KYCKLING",
                        "KILOGRAM",
                        new BigDecimal("10"),
                        new BigDecimal("1290.00")
                )));

        mockMvc.perform(get("/api/ai/contracts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleNumber").value("AVT-0100"))
                .andExpect(jsonPath("$[0].productCategory").value("KYCKLING"));
    }

    @Test
    void contracts_returnsBadGatewayWhenProductServiceIsDown() throws Exception {
        when(productServiceClient.fetchProducts())
                .thenThrow(new ProductServiceException("Kunde inte hämta avtalslistan", null));

        mockMvc.perform(get("/api/ai/contracts"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Kunde inte hämta avtalslistan"));
    }
}

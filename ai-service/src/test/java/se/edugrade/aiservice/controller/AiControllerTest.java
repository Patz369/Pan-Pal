package se.edugrade.aiservice.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import se.edugrade.aiservice.config.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.client.ProductServiceException;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.dto.HomeRecipeDto;
import se.edugrade.aiservice.service.AiService;
import se.edugrade.aiservice.service.ProductFilter;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.argThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@Import({SecurityConfig.class, ProductFilter.class})
@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiService aiService;

    @MockitoBean
    private ProductServiceClient productServiceClient;

    @ParameterizedTest
    @ValueSource(strings = {"/api/ai/chat", "/api/ai/recipes"})
    void recipeRequestsRequireAnUploadedCatalog(String path) throws Exception {
        when(productServiceClient.fetchProducts()).thenReturn(List.of());

        mockMvc.perform(post(path).with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Gör en gryta","context":"Eget underlag"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("PRODUCT_LIST_REQUIRED"))
                .andExpect(jsonPath("$.detail").value("Ladda upp en avtalslista i Produktlista först."));
        verifyNoInteractions(aiService);
    }

    @Test
    void chatWithStudentModeOffStillRequiresCatalog() throws Exception {
        when(productServiceClient.fetchProducts()).thenReturn(List.of());
        mockMvc.perform(post("/api/ai/chat").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Gör en gryta","studentMode":false}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PRODUCT_LIST_REQUIRED"));
        verifyNoInteractions(aiService);
    }

    @Test
    void studentRequestsSkipCatalogForBothEndpoints() throws Exception {
        String body = """
                {"message":"Jag har pasta, tomater och ägg","studentMode":true,"portions":2,"language":"sv"}
                """;
        when(aiService.chat(argThat(request -> request.isStudentMode() && request.getPortions() == 2
                && "sv".equals(request.getLanguage()) && request.getContext() == null)))
                .thenReturn(new ChatResponse("{\"name\":\"Tomatpasta\"}", "test"));
        when(aiService.generateHomeRecipe(argThat(request -> request.isStudentMode() && request.getPortions() == 2)))
                .thenReturn(new HomeRecipeDto("Tomatpasta", 2, "Koka pastan.", List.of(
                        new HomeRecipeDto.Ingredient("Pasta", BigDecimal.valueOf(200), "g", HomeRecipeDto.Source.AT_HOME))));

        mockMvc.perform(post("/api/ai/chat").with(jwt()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("{\"name\":\"Tomatpasta\"}"));
        mockMvc.perform(post("/api/ai/recipes").with(jwt()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients[0].name").value("Pasta"))
                .andExpect(jsonPath("$.ingredients[0].articleNumber").doesNotExist());
        verifyNoInteractions(productServiceClient);
    }

    @Test
    void studentRequestRejectsInvalidPortionsAndLanguageBeforeGeneration() throws Exception {
        mockMvc.perform(post("/api/ai/chat").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Jag har pasta","studentMode":true,"portions":0,"language":"fr"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(aiService, productServiceClient);
    }

    @Test
    void chatUsesTheAvailableCatalog() throws Exception {
        when(productServiceClient.fetchProducts()).thenReturn(List.of(
                new ProductDto("Morot", "AVT-0100", "Färska grönsaker", "kg",
                        BigDecimal.ONE, BigDecimal.TEN)));
        when(aiService.chat(argThat(request -> request.getContext().contains("AVT-0100;Morot;kg"))))
                .thenReturn(new ChatResponse("Receptförslag", "test"));

        mockMvc.perform(post("/api/ai/chat").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Gör en gryta"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("Receptförslag"));
    }

    @Test
    void veganPreferenceRemovesMeatBeforeTheAiCall() throws Exception {
        when(productServiceClient.fetchProducts()).thenReturn(List.of(
                new ProductDto("Morot", "AVT-0100", "Färska grönsaker", "kg", BigDecimal.ONE, BigDecimal.TEN),
                new ProductDto("Kycklingfilé", "AVT-0200", "Kyckling", "kg", BigDecimal.ONE, BigDecimal.TEN)));
        when(aiService.chat(argThat(request -> request.getContext().contains("AVT-0100;Morot;kg")
                && !request.getContext().contains("Kycklingfilé"))))
                .thenReturn(new ChatResponse("Receptförslag", "test"));

        mockMvc.perform(post("/api/ai/chat").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Gör en gryta","preferences":["vegansk"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("Receptförslag"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/ai/chat", "/api/ai/recipes"})
    void unknownPreferenceIsRejected(String path) throws Exception {
        mockMvc.perform(post(path).with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Gör en gryta","preferences":["keto"]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(aiService, productServiceClient);
    }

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

        mockMvc.perform(get("/api/ai/contracts").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleNumber").value("AVT-0100"))
                .andExpect(jsonPath("$[0].productCategory").value("KYCKLING"));
    }

    @Test
    void contracts_returnsBadGatewayWhenProductServiceIsDown() throws Exception {
        when(productServiceClient.fetchProducts())
                .thenThrow(new ProductServiceException("Kunde inte hämta avtalslistan", null));

        mockMvc.perform(get("/api/ai/contracts").with(jwt()))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("PRODUCT_SERVICE_ERROR"));
    }
}

package se.edugrade.aiservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import se.edugrade.aiservice.config.SecurityConfig;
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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SecurityConfig.class)
@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiService aiService;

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
                .andExpect(jsonPath("$.error").value("Kunde inte hämta avtalslistan"));
    }
}

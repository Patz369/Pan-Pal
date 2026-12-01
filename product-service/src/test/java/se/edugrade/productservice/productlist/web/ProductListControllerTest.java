package se.edugrade.productservice.productlist.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import se.edugrade.productservice.config.SecurityConfig;
import se.edugrade.productservice.productimport.CsvParsingException;
import se.edugrade.productservice.productlist.application.ProductListService;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SecurityConfig.class)
@WebMvcTest(ProductListController.class)
class ProductListControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductListService productListService;

    @Test
    @DisplayName("POST /api/product-lists returnerar metadata och radantal")
    void create_returns201WithCount() throws Exception {
        when(productListService.addList(eq("alice"), any(), eq(new ProductListDetails("Gården", "Grönt"))))
                .thenReturn(new ProductListResource("list-id", "Gården", "Grönt", 395));

        mockMvc.perform(upload().with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("list-id"))
                .andExpect(jsonPath("$.rowCount").value(395));
    }

    @Test
    @DisplayName("POST /api/product-lists med ogiltig fil returnerar 400")
    void create_invalidFile_returns400() throws Exception {
        when(productListService.addList(eq("alice"), any(), any()))
                .thenThrow(new CsvParsingException("rad 4 (AVT-0003): ogiltigt tal", null));

        mockMvc.perform(upload().with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PRODUCT_LIST"))
                .andExpect(jsonPath("$.detail").value(
                        "Importen stoppades: rad 4 (AVT-0003): ogiltigt tal. Listan är oförändrad."));
    }

    @Test
    @DisplayName("POST /api/product-lists utan inloggning returnerar 401")
    void create_withoutToken_returns401() throws Exception {
        mockMvc.perform(upload())
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(productListService);
    }

    private static MockMultipartHttpServletRequestBuilder upload() {
        var request = multipart("/api/product-lists").file(new MockMultipartFile("file", "avtalslista.csv",
                "text/csv", "innehåll".getBytes(StandardCharsets.UTF_8)));
        request.param("supplier", "Gården").param("category", "Grönt");
        return request;
    }
}

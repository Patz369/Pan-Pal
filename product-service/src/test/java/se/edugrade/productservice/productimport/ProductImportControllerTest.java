package se.edugrade.productservice.productimport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.productservice.config.SecurityConfig;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SecurityConfig.class)
@WebMvcTest(ProductImportController.class)
class ProductImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductListImportService productListImportService;

    @Test
    @DisplayName("POST /api/products/import returnerar antal importerade produkter")
    void importProductList_returns200WithCount() throws Exception {
        when(productListImportService.replaceProductList(eq("alice"), any())).thenReturn(new ImportResponse(395));

        mockMvc.perform(multipart("/api/products/import").file(createFile()).with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedProducts").value(395));
    }

    @Test
    @DisplayName("POST /api/products/import med ogiltig fil returnerar 400")
    void importProductList_invalidFile_returns400() throws Exception {
        when(productListImportService.replaceProductList(eq("alice"), any()))
                .thenThrow(new CsvParsingException("rad 4 (AVT-0003): ogiltigt tal", null));

        mockMvc.perform(multipart("/api/products/import").file(createFile()).with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PRODUCT_LIST"))
                .andExpect(jsonPath("$.detail").value(
                        "Importen stoppades: rad 4 (AVT-0003): ogiltigt tal. Listan är oförändrad."));
    }

    @Test
    @DisplayName("POST /api/products/import utan inloggning returnerar 401")
    void importProductList_withoutToken_returns401() throws Exception {
        mockMvc.perform(multipart("/api/products/import").file(createFile()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(productListImportService);
    }

    private MockMultipartFile createFile() {
        return new MockMultipartFile("file", "avtalslista.csv", "text/csv",
                "innehåll".getBytes(StandardCharsets.UTF_8));
    }
}

package se.edugrade.productservice.product.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import se.edugrade.productservice.config.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.edugrade.productservice.product.application.ProductService;
import se.edugrade.productservice.product.domain.ProductCategory;
import se.edugrade.productservice.product.domain.UnitType;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SecurityConfig.class)
@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("GET /api/products returns 200 with the list of products")
    void getAll_return200WithProducts() throws Exception {
        ProductResource resource = new ProductResource(
                "Nötfärs 10 %, kyld", "AVT-0001",
                ProductCategory.NOTKOTT.getDisplayName(), UnitType.KILOGRAM,
                new BigDecimal("10"), new BigDecimal("1040.00"));
        when(productService.findAll()).thenReturn(List.of(resource));

        mockMvc.perform(get("/api/products").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Nötfärs 10 %, kyld"))
                .andExpect(jsonPath("$[0].articleNumber").value("AVT-0001"))
                .andExpect(jsonPath("$[0].productCategory").value("Nötkött"))
                .andExpect(jsonPath("$[0].unitType").value("KILOGRAM"));
    }

    @Test
    @DisplayName("GET /api/products returns 200 with an empty list when there are no products")
    void getAll_noProducts_returnsEmptyList() throws Exception {
        when(productService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/products").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}

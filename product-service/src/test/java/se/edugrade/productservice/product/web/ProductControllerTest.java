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
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.UnitType;
import se.edugrade.productservice.productimport.ProductImportService;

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
        ProductResource resource = legacyProduct();
        when(productService.findAll("alice")).thenReturn(List.of(resource));

        mockMvc.perform(get("/api/products").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Nötfärs 10 %, kyld"))
                .andExpect(jsonPath("$[0].articleNumber").value("AVT-0001"))
                .andExpect(jsonPath("$[0].productCategory").value("Nötkött"))
                .andExpect(jsonPath("$[0].unit").value("kg"))
                .andExpect(jsonPath("$[0].nutritionEstimate").doesNotHaveJsonPath())
                .andExpect(jsonPath("$[0].allergens.status").value("UNKNOWN"));
    }

    @Test
    @DisplayName("GET /api/products returns 200 with an empty list when there are no products")
    void getAll_noProducts_returnsEmptyList() throws Exception {
        when(productService.findAll("alice")).thenReturn(List.of());

        mockMvc.perform(get("/api/products").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/products?search=... returns matching products")
    void getAll_withSearch_returnsMatches() throws Exception {
        ProductResource resource = legacyProduct();
        when(productService.search("alice", "nöt")).thenReturn(List.of(resource));

        mockMvc.perform(get("/api/products").param("search", "nöt").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Nötfärs 10 %, kyld"))
                .andExpect(jsonPath("$[0].articleNumber").value("AVT-0001"));
    }

    @Test
    @DisplayName("GET /api/products?search=... returns an empty list when nothing matches")
    void getAll_withSearchNoMatches_returnsEmptyList() throws Exception {
        when(productService.search("alice", "xyz")).thenReturn(List.of());

        mockMvc.perform(get("/api/products").param("search", "xyz").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /api/products with blank search returns all products")
    void getAll_blankSearch_returnsAll() throws Exception {
        ProductResource resource = legacyProduct();
        when(productService.search("alice", "")).thenReturn(List.of(resource));

        mockMvc.perform(get("/api/products").param("search", "").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/products?search=AVT-0001 returns the exact product")
    void getAll_withExactArticleNumber_returnsMatch() throws Exception {
        ProductResource resource = legacyProduct();
        when(productService.search("alice", "AVT-0001")).thenReturn(List.of(resource));

        mockMvc.perform(get("/api/products").param("search", "AVT-0001").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleNumber").value("AVT-0001"));
    }

    @Test
    @DisplayName("GET /api/products?search=0001 returns an empty list for a partial article number")
    void getAll_withPartialArticleNumber_returnsEmptyList() throws Exception {
        when(productService.search("alice", "0001")).thenReturn(List.of());

        mockMvc.perform(get("/api/products").param("search", "0001").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAll_exposesImportedNutritionAndAllergenStates() throws Exception {
        List<Product> products;
        try (var csv = getClass().getResourceAsStream("/avtalslista.csv")) {
            products = new ProductImportService().importProducts(csv);
        }
        var resources = List.of("AVT-0326", "AVT-0001", "AVT-0236", "AVT-0329").stream()
                .map(article -> products.stream().filter(product -> article.equals(product.getArticleNumber()))
                        .findFirst().orElseThrow())
                .map(ProductResource::from)
                .toList();
        when(productService.findAll("alice")).thenReturn(resources);

        mockMvc.perform(get("/api/products").with(jwt().jwt(token -> token.subject("alice"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nutritionEstimate.basis").value("per_100_g"))
                .andExpect(jsonPath("$[0].nutritionEstimate.energyKcal").value(554))
                .andExpect(jsonPath("$[0].nutritionEstimate.proteinG").value(7))
                .andExpect(jsonPath("$[0].nutritionEstimate.carbohydratesG").value(46))
                .andExpect(jsonPath("$[0].nutritionEstimate.fatG").value(38))
                .andExpect(jsonPath("$[0].allergens.status").value("DECLARED"))
                .andExpect(jsonPath("$[0].allergens.contains[0]").value("Soja"))
                .andExpect(jsonPath("$[0].allergens.mayContain[0]").value("Mjölk"))
                .andExpect(jsonPath("$[0].allergens.mayContain[1]").value("Nötter"))
                .andExpect(jsonPath("$[1].allergens.status").value("NONE_DECLARED"))
                .andExpect(jsonPath("$[2].allergens.status").value("UNKNOWN"))
                .andExpect(jsonPath("$[3].allergens.status").value("NOT_FOOD"))
                .andExpect(jsonPath("$[3].nutritionEstimate").doesNotHaveJsonPath());
    }

    private ProductResource legacyProduct() {
        return ProductResource.from(new Product("Nötfärs 10 %, kyld", "AVT-0001", ProductCategory.NOTKOTT,
                UnitType.KILOGRAM, new BigDecimal("10"), new BigDecimal("1040.00")));
    }
}

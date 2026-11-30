package se.edugrade.productservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import se.edugrade.productservice.product.domain.Product;
import se.edugrade.productservice.product.domain.ProductCategory;
import se.edugrade.productservice.product.domain.UnitType;
import se.edugrade.productservice.product.persistence.ProductRepository;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductServiceApplicationTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @Transactional
    void usersOnlyReadSearchAndReplaceTheirOwnProducts() throws Exception {
        String aliceSubject = UUID.randomUUID().toString();
        String bobSubject = UUID.randomUUID().toString();
        var alice = jwt().jwt(token -> token.subject(aliceSubject));
        var bob = jwt().jwt(token -> token.subject(bobSubject));
        productRepository.saveAndFlush(new Product("Demo", "AVT-DEMO", ProductCategory.NOTKOTT,
                UnitType.KILOGRAM, BigDecimal.ONE, BigDecimal.TEN));

        mvc.perform(multipart("/api/products/import").file(csv("AVT-1", "Morot")).with(alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$.importedProducts").value(1));

        mvc.perform(get("/api/products").with(bob))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        for (String query : new String[]{"AVT-1", "morot", "AVT-DEMO", ""}) {
            mvc.perform(get("/api/products").param("search", query).with(bob))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        }

        mvc.perform(multipart("/api/products/import").file(csv("AVT-1", "Potatis")).with(bob))
                .andExpect(status().isOk());
        mvc.perform(get("/api/products").param("search", "AVT-1").with(alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].articleName").value("Morot"));

        mvc.perform(multipart("/api/products/import").file(csv("AVT-2", "Gurka"))
                        .param("ownerSubject", bobSubject).with(alice))
                .andExpect(status().isOk());
        mvc.perform(get("/api/products").with(alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Gurka"));
        mvc.perform(get("/api/products").with(bob))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Potatis"));
    }

    private MockMultipartFile csv(String articleNumber, String articleName) {
        String content = """
                Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr)
                %s;%s;Färska grönsaker;kg;1;15
                """.formatted(articleNumber, articleName);
        return new MockMultipartFile("file", "avtalslista.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }
}

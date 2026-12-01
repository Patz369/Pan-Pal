package se.edugrade.productservice;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductServiceApplicationTests {
    @Autowired
    private MockMvc mvc;

    @Test
    @Transactional
    void usersOnlyReadSearchAndReplaceTheirOwnProducts() throws Exception {
        String aliceSubject = UUID.randomUUID().toString();
        String bobSubject = UUID.randomUUID().toString();
        var alice = jwt().jwt(token -> token.subject(aliceSubject));
        var bob = jwt().jwt(token -> token.subject(bobSubject));
        mvc.perform(get("/api/product-lists").with(alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        var result = mvc.perform(newList(csv("AVT-1", "Morot"), "Gården").with(alice))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rowCount").value(1)).andReturn();
        String listId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/api/products").with(bob))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        for (String query : new String[]{"AVT-1", "morot", ""}) {
            mvc.perform(get("/api/products").param("search", query).with(bob))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        }

        mvc.perform(newList(csv("AVT-1", "Potatis"), "Grossisten").with(bob))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/products").param("search", "AVT-1").with(alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].articleName").value("Morot"));

        mvc.perform(multipart(HttpMethod.PUT, "/api/product-lists/{id}/products", listId).file(csv("AVT-2", "Gurka"))
                        .param("ownerSubject", bobSubject).with(alice))
                .andExpect(status().isOk());
        mvc.perform(get("/api/products").with(alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Gurka"));
        mvc.perform(get("/api/products").with(bob))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Potatis"));
    }

    @Test
    @Transactional
    void managesMultipleListsWithoutBreakingTheSharedProductContract() throws Exception {
        var owner = jwt().jwt(token -> token.subject(UUID.randomUUID().toString()));
        var other = jwt().jwt(token -> token.subject(UUID.randomUUID().toString()));

        var result = mvc.perform(multipart("/api/product-lists").file(csv("NY-1", "Gurka"))
                        .param("supplier", "Gården").param("category", "Grönsaker").with(owner))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rowCount").value(1)).andReturn();
        String listId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        mvc.perform(multipart("/api/product-lists").file(csv("NY-2", "Kål"))
                        .param("supplier", "Grossisten").param("category", "Frukt och grönt").with(owner))
                .andExpect(status().isCreated());

        mvc.perform(multipart("/api/product-lists").file(csv("ny-1", "Potatis"))
                        .param("supplier", "Grossisten").param("category", "Grönsaker").with(owner))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_PRODUCT_LIST"));

        String details = """
                {"supplier":"Ny gård","category":"Frukt och grönt"}
                """;
        mvc.perform(put("/api/product-lists/{id}", listId).with(other)
                        .contentType(MediaType.APPLICATION_JSON).content(details))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PRODUCT_LIST_NOT_FOUND"));
        mvc.perform(put("/api/product-lists/{id}", listId).with(owner)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mvc.perform(put("/api/product-lists/{id}", listId).with(owner)
                        .contentType(MediaType.APPLICATION_JSON).content(details))
                .andExpect(status().isOk()).andExpect(jsonPath("$.supplier").value("Ny gård"))
                .andExpect(jsonPath("$.rowCount").value(1));
        mvc.perform(get("/api/product-lists").with(other))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/product-lists").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/product-lists/{id}/products", listId).with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleName").value("Gurka"));
        mvc.perform(get("/api/product-lists/{id}/products", listId).with(other))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PRODUCT_LIST_NOT_FOUND"));

        mvc.perform(multipart(HttpMethod.PUT, "/api/product-lists/{id}/products", listId)
                        .file(csv("NY-1", "Ny gurka")).with(other))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PRODUCT_LIST_NOT_FOUND"));
        mvc.perform(multipart(HttpMethod.PUT, "/api/product-lists/{id}/products", listId)
                        .file(csv("ny-2", "Ny gurka")).with(owner))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_PRODUCT_LIST"));
        mvc.perform(get("/api/product-lists/{id}/products", listId).with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].articleName").value("Gurka"));

        mvc.perform(multipart(HttpMethod.PUT, "/api/product-lists/{id}/products", listId)
                        .file(csv("NY-1", "Ny gurka", "NY-3;Tomat;Färska grönsaker;kg;1;12")).with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(listId))
                .andExpect(jsonPath("$.supplier").value("Ny gård")).andExpect(jsonPath("$.rowCount").value(2));
        mvc.perform(get("/api/products").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get("/api/products").param("search", "ny-1").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].articleName").value("Ny gurka"))
                .andExpect(jsonPath("$[0].productListId").doesNotHaveJsonPath());
    }

    @Test
    @Transactional
    void deletesOnlyTheRequestedListAndItsProducts() throws Exception {
        var owner = jwt().jwt(token -> token.subject(UUID.randomUUID().toString()));
        var other = jwt().jwt(token -> token.subject(UUID.randomUUID().toString()));

        var keepResult = mvc.perform(newList(csv("KEEP-1", "Morot"), "Grossisten").with(owner))
                .andExpect(status().isCreated()).andReturn();
        String keptListId = JsonPath.read(keepResult.getResponse().getContentAsString(), "$.id");
        var result = mvc.perform(multipart("/api/product-lists").file(csv("NY-1", "Gurka"))
                        .param("supplier", "Gården").param("category", "Grönsaker").with(owner))
                .andExpect(status().isCreated()).andReturn();
        String listId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mvc.perform(delete("/api/product-lists/{id}", listId).with(other))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PRODUCT_LIST_NOT_FOUND"));
        mvc.perform(delete("/api/product-lists/{id}", listId).with(owner))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(delete("/api/product-lists/{id}", listId).with(owner))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("PRODUCT_LIST_NOT_FOUND"));
        mvc.perform(get("/api/product-lists").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(keptListId));
        mvc.perform(get("/api/products").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].articleNumber").value("KEEP-1"));

        mvc.perform(delete("/api/product-lists/{id}", keptListId).with(owner)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/product-lists").with(owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    private MockMultipartHttpServletRequestBuilder newList(MockMultipartFile file, String supplier) {
        var request = multipart("/api/product-lists").file(file);
        request.param("supplier", supplier).param("category", "Grönsaker");
        return request;
    }

    private MockMultipartFile csv(String articleNumber, String articleName, String... extraRows) {
        String content = """
                Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr)
                %s;%s;Färska grönsaker;kg;1;15
                """.formatted(articleNumber, articleName) + String.join("\n", extraRows);
        return new MockMultipartFile("file", "avtalslista.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }
}

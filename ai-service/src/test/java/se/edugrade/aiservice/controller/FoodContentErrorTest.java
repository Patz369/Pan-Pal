package se.edugrade.aiservice.controller;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.config.import=",
        "spring.ai.openai.api-key=test-not-a-real-key",
        "openrouter.api-key=test-not-a-real-key"
})
@AutoConfigureMockMvc
class FoodContentErrorTest {

    private static final AtomicInteger spoonacularRequests = new AtomicInteger();
    private static HttpServer spoonacular;

    @Autowired
    private MockMvc mockMvc;

    @BeforeAll
    static void startSpoonacular() throws IOException {
        spoonacular = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        spoonacular.createContext("/", exchange -> {
            spoonacularRequests.incrementAndGet();
            try (exchange) {
                exchange.sendResponseHeaders(500, -1);
            }
        });
        spoonacular.start();
    }

    @AfterAll
    static void stopSpoonacular() {
        if (spoonacular != null) {
            spoonacular.stop(0);
        }
    }

    @DynamicPropertySource
    static void spoonacularProperties(DynamicPropertyRegistry registry) {
        registry.add("spoonacular.base-url", () -> "http://127.0.0.1:" + spoonacular.getAddress().getPort());
    }

    @Nested
    @TestPropertySource(properties = "spoonacular.api-key=")
    class WithoutApiKey {

        @ParameterizedTest
        @ValueSource(strings = {"trivia", "jokes"})
        void returnsServiceUnavailableWithoutContactingSpoonacular(String path) throws Exception {
            expectUnavailable(path, HttpStatus.SERVICE_UNAVAILABLE, 0);
        }
    }

    @Nested
    @TestPropertySource(properties = "spoonacular.api-key=test-not-a-real-key")
    class WithApiKey {

        @ParameterizedTest
        @ValueSource(strings = {"trivia", "jokes"})
        void returnsBadGatewayWhenSpoonacularFails(String path) throws Exception {
            expectUnavailable(path, HttpStatus.BAD_GATEWAY, 1);
        }
    }

    private void expectUnavailable(String path, HttpStatus expectedStatus, int expectedRequests) throws Exception {
        int requestsBefore = spoonacularRequests.get();

        mockMvc.perform(get("/api/food/{path}", path).with(jwt()))
                .andExpect(status().is(expectedStatus.value()))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(expectedStatus.value()))
                .andExpect(jsonPath("$.code").value("FOOD_CONTENT_UNAVAILABLE"));

        assertThat(spoonacularRequests.get() - requestsBefore).isEqualTo(expectedRequests);
    }
}

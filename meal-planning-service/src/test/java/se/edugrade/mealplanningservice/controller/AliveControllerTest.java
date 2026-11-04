package se.edugrade.mealplanningservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AliveController.class)
class AliveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/alive/ping returns 200 with message")
    void ping_returns200WithMessage() throws Exception {
        mockMvc.perform(get("/api/alive/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string("meal-planning-service is running"));
    }
}

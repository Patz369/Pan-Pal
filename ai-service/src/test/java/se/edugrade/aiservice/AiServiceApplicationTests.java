package se.edugrade.aiservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import se.edugrade.aiservice.service.RecipeContentParser;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.config.import=",
        "spring.ai.openai.api-key=test-not-a-real-key",
        "openrouter.api-key=test-not-a-real-key"
})
class AiServiceApplicationTests {

    @Autowired
    private RecipeContentParser parser;

    @Test
    void contextLoadsWithSpringManagedRecipeParser() {
        var recipes = parser.parse("""
                {"name":"Test recipe","portions":4,"instructions":"Cook.","ingredients":[]}
                """);

        assertThat(recipes).hasSize(1);
        assertThat(recipes.getFirst().name()).isEqualTo("Test recipe");
        assertThat(recipes.getFirst().portions()).isEqualTo(4);
    }
}

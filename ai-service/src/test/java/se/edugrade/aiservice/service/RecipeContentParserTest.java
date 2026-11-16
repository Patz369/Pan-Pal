package se.edugrade.aiservice.service;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.edugrade.aiservice.dto.RecipeDto;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecipeContentParserTest {

    private static final String RECIPE_JSON = """
            [
              {
                "name": "Kycklingpasta",
                "portions": 4,
                "instructions": "1. Koka pastan. 2. Stek kycklingen.",
                "ingredients": [
                  {
                    "articleNumber": "AVT-0100",
                    "articleName": "Kycklingfilé",
                    "amount": 0.5,
                    "unit": "kg"
                  }
                ]
              }
            ]
            """;

    private RecipeContentParser parser;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        parser = new RecipeContentParser(objectMapper);
    }

    @Test
    @DisplayName("parse parses a JSON array of recipes")
    void parse_array_returnsRecipes() {
        List<RecipeDto> recipes = parser.parse(RECIPE_JSON);

        assertThat(recipes).hasSize(1);
        assertRecipe(recipes.get(0));
    }

    @Test
    @DisplayName("parse parses a JSON object with a recipes field")
    void parse_wrapper_returnsRecipes() {
        String json = """
                {
                  "type": "recipes",
                  "recipes": %s
                }
                """.formatted(RECIPE_JSON);

        List<RecipeDto> recipes = parser.parse(json);

        assertThat(recipes).hasSize(1);
        assertRecipe(recipes.get(0));
    }

    @Test
    @DisplayName("parse parses a single recipe object")
    void parse_singleRecipe_returnsOneRecipe() {
        String json = """
                {
                  "name": "Kycklingpasta",
                  "portions": 4,
                  "instructions": "1. Koka pastan. 2. Stek kycklingen.",
                  "ingredients": [
                    {
                      "articleNumber": "AVT-0100",
                      "articleName": "Kycklingfilé",
                      "amount": 0.5,
                      "unit": "kg"
                    }
                  ]
                }
                """;

        List<RecipeDto> recipes = parser.parse(json);

        assertThat(recipes).hasSize(1);
        assertThat(recipes.get(0).name()).isEqualTo("Kycklingpasta");
    }

    @Test
    @DisplayName("parse kastar AI:ns felmeddelande när svaret är ett error-objekt")
    void parse_errorObject_throwsWithAiMessage() {
        String json = """
                { "error": "Avtalslistan saknas i underlaget." }
                """;

        assertThatThrownBy(() -> parser.parse(json))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Avtalslistan saknas");
    }

    @Test
    @DisplayName("parse strips markdown code fences")
    void parse_codeFence_returnsRecipes() {
        String json = """
                ```json
                %s
                ```
                """.formatted(RECIPE_JSON);

        List<RecipeDto> recipes = parser.parse(json);

        assertThat(recipes).hasSize(1);
        assertRecipe(recipes.get(0));
    }

    @Test
    @DisplayName("parse maps articleNumber, articleName, amount and unit")
    void parse_llmFormat_returnsFields() {
        String json = """
                {
                  "name": "Köttfärssås",
                  "portions": 4,
                  "instructions": "1. Fräs löken. 2. Bryn färsen.",
                  "ingredients": [
                    {
                      "articleNumber": "AVT-0001",
                      "articleName": "Nötfärs 10 %, kyld",
                      "amount": 0.5,
                      "unit": "kg"
                    },
                    {
                      "articleNumber": "AVT-0099",
                      "articleName": "Gul lök",
                      "amount": 0.2,
                      "unit": "kg"
                    }
                  ]
                }
                """;

        List<RecipeDto> recipes = parser.parse(json);

        assertThat(recipes).hasSize(1);
        assertThat(recipes.get(0).name()).isEqualTo("Köttfärssås");
        assertThat(recipes.get(0).portions()).isEqualTo(4);
        assertThat(recipes.get(0).instructions()).isEqualTo("1. Fräs löken. 2. Bryn färsen.");
        assertThat(recipes.get(0).ingredients()).hasSize(2);
        assertThat(recipes.get(0).ingredients().get(0).articleNumber()).isEqualTo("AVT-0001");
        assertThat(recipes.get(0).ingredients().get(0).articleName())
                .isEqualTo("Nötfärs 10 %, kyld");
        assertThat(recipes.get(0).ingredients().get(0).amount()).isEqualByComparingTo("0.5");
        assertThat(recipes.get(0).ingredients().get(0).unit()).isEqualTo("kg");
    }

    @Test
    @DisplayName("parse returns an empty list for blank content")
    void parse_blank_returnsEmptyList() {
        assertThat(parser.parse(null)).isEmpty();
        assertThat(parser.parse("   ")).isEmpty();
    }

    @Test
    @DisplayName("parse throws IllegalArgumentException for invalid JSON")
    void parse_invalid_throws() {
        assertThatThrownBy(() -> parser.parse("detta är inte json"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Kunde inte parsa recepten");
    }

    private void assertRecipe(RecipeDto recipe) {
        assertThat(recipe.name()).isEqualTo("Kycklingpasta");
        assertThat(recipe.portions()).isEqualTo(4);
        assertThat(recipe.instructions()).isEqualTo("1. Koka pastan. 2. Stek kycklingen.");
        assertThat(recipe.ingredients()).hasSize(1);

        var ingredient = recipe.ingredients().get(0);
        assertThat(ingredient.articleNumber()).isEqualTo("AVT-0100");
        assertThat(ingredient.articleName()).isEqualTo("Kycklingfilé");
        assertThat(ingredient.amount()).isEqualByComparingTo("0.5");
        assertThat(ingredient.unit()).isEqualTo("kg");
    }
}

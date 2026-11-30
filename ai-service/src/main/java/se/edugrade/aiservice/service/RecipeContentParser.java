package se.edugrade.aiservice.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import se.edugrade.aiservice.dto.HomeRecipeDto;
import se.edugrade.aiservice.dto.RecipeDto;

import java.util.ArrayList;
import java.util.List;

/**
 * Gör om AI-svarets content till typade recept.
 *
 * Det nya formatet i ai-behavior.txt är ett enda JSON-objekt:
 *  - ett recept: { "name": "...", "portions": 4, "instructions": "...", "ingredients": [...] }
 *  - ett fel:    { "error": "Kort förklaring" }
 *
 * Arrayer och { "recipes": [...] } stöds fortfarande för bakåtkompatibilitet.
 */
@Service
public class RecipeContentParser {

    private final ObjectMapper objectMapper;

    public RecipeContentParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<RecipeDto> parse(String content) {
        if (content == null || content.isBlank()) {
            return List.of();
        }

        String json = stripCodeFence(content.trim());

        try {
            JsonNode root = objectMapper.readTree(json);
            return parseRoot(root);
        } catch (RecipeValidationException exception) {
            // AI:ns eget felmeddelande ska nå användaren oförändrat.
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Kunde inte parsa recepten från AI-svaret",
                    exception
            );
        }
    }

    public HomeRecipeDto parseHomeRecipe(String content, int portions) {
        if (content == null || content.isBlank()) {
            throw new RecipeValidationException("AI returnerade inget recept");
        }

        String json = stripCodeFence(content.trim());
        HomeRecipeDto recipe;
        try {
            JsonNode root = objectMapper.readTree(json);
            if (hasError(root.get("error"))) {
                throw new RecipeValidationException(root.get("error").asText().trim());
            }
            if (!root.path("portions").isIntegralNumber() || !root.path("ingredients").isArray()) {
                throw new RecipeValidationException("Hemmareceptet saknar giltiga portioner eller ingredienser");
            }
            for (JsonNode ingredient : root.path("ingredients")) {
                if (!ingredient.path("amount").isNumber() || !ingredient.path("source").isTextual()) {
                    throw new RecipeValidationException("Hemmareceptet innehåller en ogiltig ingrediens");
                }
            }
            recipe = objectMapper.readerFor(HomeRecipeDto.class)
                    .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readValue(json);
        } catch (RecipeValidationException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new RecipeValidationException("Kunde inte läsa hemmareceptet från AI-svaret");
        }

        validateHomeRecipe(recipe, portions);
        return recipe;
    }

    public String toJson(HomeRecipeDto recipe) {
        return objectMapper.writeValueAsString(recipe);
    }

    private void validateHomeRecipe(HomeRecipeDto recipe, int portions) {
        if (recipe == null || !validText(recipe.name(), 255) || !validText(recipe.instructions(), 5000)
                || recipe.portions() != portions || recipe.ingredients() == null || recipe.ingredients().isEmpty()) {
            throw new RecipeValidationException("Hemmareceptet saknar giltiga receptuppgifter eller har fel antal portioner");
        }

        boolean hasIngredientAtHome = false;
        for (HomeRecipeDto.Ingredient ingredient : recipe.ingredients()) {
            if (ingredient == null || !validText(ingredient.name(), 255) || !validText(ingredient.unit(), 40)
                    || ingredient.amount() == null || ingredient.amount().signum() <= 0 || ingredient.source() == null) {
                throw new RecipeValidationException("Hemmareceptet innehåller en ogiltig ingrediens");
            }
            hasIngredientAtHome |= ingredient.source() == HomeRecipeDto.Source.AT_HOME;
        }
        if (!hasIngredientAtHome) {
            throw new RecipeValidationException("Hemmareceptet måste använda minst en ingrediens som användaren har hemma");
        }
    }

    private boolean validText(String text, int maxLength) {
        return text != null && !text.isBlank() && text.length() <= maxLength;
    }

    private List<RecipeDto> parseRoot(JsonNode root) {
        if (root == null || root.isNull()) {
            return List.of();
        }

        if (root.isArray()) {
            return parseRecipes(root);
        }

        if (!root.isObject()) {
            throw new IllegalArgumentException(
                    "AI-svaret är inte ett JSON-objekt eller en JSON-array");
        }

        JsonNode error = root.get("error");
        if (hasError(error)) {
            throw new RecipeValidationException(error.asText().trim());
        }

        JsonNode recipes = root.get("recipes");
        if (recipes != null && recipes.isArray()) {
            return parseRecipes(recipes);
        }

        return List.of(objectMapper.treeToValue(root, RecipeDto.class));
    }

    private List<RecipeDto> parseRecipes(JsonNode recipesNode) {
        List<RecipeDto> recipes = new ArrayList<>();

        for (JsonNode recipeNode : recipesNode) {
            JsonNode error = recipeNode.get("error");
            if (hasError(error)) {
                throw new RecipeValidationException(error.asText().trim());
            }

            recipes.add(objectMapper.convertValue(recipeNode, RecipeDto.class));
        }

        return recipes;
    }

    private boolean hasError(JsonNode error) {
        return error != null && error.isTextual() && !error.asText().isBlank();
    }

    private String stripCodeFence(String content) {
        if (!content.startsWith("```")) {
            return content;
        }

        int firstLineEnd = content.indexOf('\n');
        int lastFence = content.lastIndexOf("```");

        if (firstLineEnd < 0 || lastFence <= firstLineEnd) {
            return content;
        }

        return content.substring(firstLineEnd + 1, lastFence).trim();
    }
}

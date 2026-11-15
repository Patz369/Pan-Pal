package se.edugrade.aiservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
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

    private List<RecipeDto> parseRoot(JsonNode root) throws JsonProcessingException {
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

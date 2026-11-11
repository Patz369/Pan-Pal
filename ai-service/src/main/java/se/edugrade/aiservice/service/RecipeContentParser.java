package se.edugrade.aiservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import se.edugrade.aiservice.dto.RecipeDto;

import java.io.IOException;
import java.util.List;

/**
 * Gör om AI-svarets content till typade recept.
 *
 * Stödjer:
 *  - en JSON-array: [ { ... }, { ... } ]
 *  - ett objekt med "recipes": { "recipes": [ ... ] }
 *  - ett enskilt recept: { "name": "...", "ingredients": [ ... ] }
 *  - JSON inuti markdown-kodblock: ```json ... ```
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
            return objectMapper.readValue(json, new TypeReference<List<RecipeDto>>() {
            });
        } catch (IOException arrayException) {
            return parseObject(json);
        }
    }

    private List<RecipeDto> parseObject(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode recipesNode = root.get("recipes");

            if (recipesNode != null && recipesNode.isArray()) {
                return objectMapper.convertValue(
                        recipesNode,
                        new TypeReference<List<RecipeDto>>() {
                        }
                );
            }
        } catch (IOException ignored) {
            // Prova som ett enskilt recept istället.
        }

        try {
            RecipeDto singleRecipe = objectMapper.readValue(json, RecipeDto.class);
            return List.of(singleRecipe);
        } catch (IOException singleRecipeException) {
            throw new IllegalArgumentException(
                    "Kunde inte parsa recepten från AI-svaret",
                    singleRecipeException
            );
        }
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

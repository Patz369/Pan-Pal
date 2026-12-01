package se.edugrade.mealplanningservice.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.edugrade.mealplanningservice.dto.AiRecipeResponse;
import se.edugrade.mealplanningservice.dto.RecipeSuggestionRequest;
import se.edugrade.mealplanningservice.service.RecipeSuggestionService;

@RestController
@RequestMapping("/api/recipes/suggest")
public class RecipeSuggestionController {

    private final RecipeSuggestionService recipeSuggestionService;

    public RecipeSuggestionController(RecipeSuggestionService recipeSuggestionService) {
        this.recipeSuggestionService = recipeSuggestionService;
    }

    @PostMapping
    public AiRecipeResponse suggestRecipe(@Valid @RequestBody RecipeSuggestionRequest request) {
        return recipeSuggestionService.suggestRecipe(request);
    }
}

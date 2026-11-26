package se.edugrade.mealplanningservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.edugrade.mealplanningservice.dto.RecipeResponse;
import se.edugrade.mealplanningservice.dto.SaveRecipeRequest;
import se.edugrade.mealplanningservice.service.RecipeService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void saveRecipe(@Valid @RequestBody SaveRecipeRequest request, Principal principal) {
        recipeService.saveRecipe(request, principal.getName());
    }

    @GetMapping
    public ResponseEntity<List<RecipeResponse>> getSavedRecipes(Principal principal) {
        return ResponseEntity.ok(recipeService.getSavedRecipes(principal.getName()));
    }

    @GetMapping(params = "search")
    public ResponseEntity<List<RecipeResponse>> searchSavedRecipes(@RequestParam(name = "search") String search, Principal principal) {
        return ResponseEntity.ok(recipeService.searchSavedRecipes(principal.getName(), search));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id, Principal principal) {
        recipeService.deleteSavedRecipe(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecipeResponse> updateRecipe(@PathVariable Long id, @Valid @RequestBody SaveRecipeRequest request, Principal principal) {
        return ResponseEntity.ok(recipeService.updateRecipe(id, request, principal.getName()));
    }
}

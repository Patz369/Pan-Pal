package se.edugrade.mealplanningservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.edugrade.mealplanningservice.dto.RecipeResponse;
import se.edugrade.mealplanningservice.dto.SaveRecipeRequest;
import se.edugrade.mealplanningservice.service.RecipeService;
import se.edugrade.mealplanningservice.service.RecipeSaveException;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;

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

    @ExceptionHandler(RecipeSaveException.class)
    public ProblemDetail handleSaveError(RecipeSaveException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(exception.getStatus(), exception.getMessage());
        problem.setProperty("code", exception.getCode());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationError(MethodArgumentNotValidException exception) {
        String fields = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField()).distinct().sorted().collect(java.util.stream.Collectors.joining(", "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Receptet innehåller saknade eller ogiltiga uppgifter: " + fields + ". Receptet har inte sparats.");
    }
}

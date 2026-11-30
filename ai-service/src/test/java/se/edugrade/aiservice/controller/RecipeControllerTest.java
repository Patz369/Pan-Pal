package se.edugrade.aiservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.dto.RecipeIngredientDto;
import se.edugrade.aiservice.exception.GlobalExceptionHandler;
import se.edugrade.aiservice.service.AiService;
import se.edugrade.aiservice.service.ProductFilter;
import se.edugrade.aiservice.service.RecipeValidationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Testar /recipes-endpointen utan Spring-context.
 *
 * På så sätt påverkas testet inte av JWT-säkerheten som finns på main,
 * och det fungerar både före och efter merge.
 */
class RecipeControllerTest {

    private final AiService aiService = mock(AiService.class);
    private final ProductServiceClient productServiceClient = mock(ProductServiceClient.class);
    private final AiController controller = new AiController(aiService, productServiceClient, new ProductFilter());
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("POST /api/ai/recipes returnerar ett validerat recept")
    void recipes_returnsValidatedRecipe() {
        when(productServiceClient.fetchProducts()).thenReturn(List.of(
                new ProductDto("Nötfärs 10 %, kyld", "AVT-0001", "Nötkött", "kg",
                        BigDecimal.TEN, new BigDecimal("1040.00"))));
        when(aiService.generateRecipe(any())).thenReturn(recipe());

        ChatRequest request = new ChatRequest();
        request.setMessage("Ge mig ett recept på köttfärssås");

        ResponseEntity<RecipeDto> response = controller.recipes(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().name()).isEqualTo("Köttfärssås");
        assertThat(response.getBody().ingredients().getFirst().articleNumber())
                .isEqualTo("AVT-0001");
    }

    @Test
    @DisplayName("POST /api/ai/recipes ger 400 när meddelandet är tomt")
    void recipes_blankMessage_returns400() {
        ChatRequest request = new ChatRequest();
        request.setMessage("   ");

        ResponseEntity<RecipeDto> response = controller.recipes(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("handleRecipeValidationException ger 400 med felmeddelandet")
    void handleRecipeValidationException_returns400() {
        ProblemDetail response =
                handler.handleRecipeValidationException(
                        new RecipeValidationException("Avtalslistan saknas"));
        assertThat(response.getProperties()).containsEntry("code", "AI_INVALID_RECIPE");
        assertThat(response.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY.value());
    }

    private RecipeDto recipe() {
        return new RecipeDto(
                "Köttfärssås",
                4,
                "1. Fräs löken. 2. Bryn färsen.",
                List.of(new RecipeIngredientDto(
                        "AVT-0001",
                        "Nötfärs 10 %, kyld",
                        new BigDecimal("0.5"),
                        "kg"
                ))
        );
    }
}

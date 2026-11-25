package se.edugrade.aiservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.service.AiService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final ProductServiceClient productServiceClient;

    public AiController(AiService aiService, ProductServiceClient productServiceClient) {
        this.aiService = aiService;
        this.productServiceClient = productServiceClient;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        request.setContext(withProductList(request.getContext()));
        return ResponseEntity.ok(aiService.chat(request));
    }

    @PostMapping("/recipes")
    public ResponseEntity<RecipeDto> recipes(@Valid @RequestBody ChatRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        request.setContext(withProductList(request.getContext()));

        return ResponseEntity.ok(aiService.generateRecipe(request));
    }
    /*
     * CLOUD CODE
     * Lägger avtalslistan från product-service först i underlaget,
     * följd av eventuellt underlag som skickats med i anropet.
     */
    private String withProductList(String requestContext) {
        List<ProductDto> products = productServiceClient.fetchProducts();
        if (products.isEmpty()) {
            var error = new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ladda upp en avtalslista i Produktlista först.");
            error.getBody().setProperty("code", "PRODUCT_LIST_REQUIRED");
            throw error;
        }

        String productList = products.stream()
                .map(p -> p.articleNumber() + ";" + p.articleName() + ";" + p.unit())
                .collect(Collectors.joining("\n"));
        String section = "Avtalslista (artikelnummer;namn;enhet). Använd endast dessa produkter:\n" + productList;
        return (requestContext == null || requestContext.isBlank())
                ? section
                : section + "\n\n" + requestContext;
    }

    /**
     * Visar avtalslistan som ai-service har tagit emot från product-service.
     * Bra för att demonstrera mikrotjänstkommunikationen.
     */
    @GetMapping("/contracts")
    public ResponseEntity<List<ProductDto>> contracts() {
        return ResponseEntity.ok(productServiceClient.fetchProducts());
    }
}

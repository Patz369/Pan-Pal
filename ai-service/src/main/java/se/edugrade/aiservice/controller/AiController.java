package se.edugrade.aiservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.client.ProductServiceException;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.dto.RecipeDto;
import se.edugrade.aiservice.service.AiService;
import se.edugrade.aiservice.service.RecipeValidationException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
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
    public ResponseEntity<List<RecipeDto>> recipes(@Valid @RequestBody ChatRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        request.setContext(withProductList(request.getContext()));

        return ResponseEntity.ok(aiService.generateRecipes(request));
    }
    /*
     * CLOUD CODE
     * Lägger avtalslistan från product-service först i underlaget,
     * följd av eventuellt underlag som skickats med i anropet.
     */
    private String withProductList(String requestContext) {
        String productList = buildProductList();
        if (productList.isBlank()) {
            return requestContext;   // product-service svarade inte, modellen svarar då att listan saknas
        }

        String section = "Avtalslista (artikelnummer;namn;enhet). Använd endast dessa produkter:\n" + productList;
        return (requestContext == null || requestContext.isBlank())
                ? section
                : section + "\n\n" + requestContext;
    }

    /*
     * CLOUD CODE
     * En rad per produkt: AVT-0001;Nötfärs 10 %, kyld;kg
     * Korta enheter håller listan under AiServices gräns på 12 000 tecken.
     */
    private String buildProductList() {
        try {
            return productServiceClient.fetchProducts().stream()
                    .map(p -> p.articleNumber() + ";" + p.articleName() + ";" + unitAbbreviation(p.unitType()))
                    .collect(Collectors.joining("\n"));
        } catch (ProductServiceException e) {
            return "";
        }
    }

    //Gör listan kortare då man sparar tecken per artikel
    private String unitAbbreviation(String unitType) {
        return switch (unitType) {
            case "KILOGRAM" -> "kg";
            case "LITER" -> "L";
            case "STYCK" -> "st";
            default -> unitType;
        };
    }

    /**
     * Visar avtalslistan som ai-service har tagit emot från product-service.
     * Bra för att demonstrera mikrotjänstkommunikationen.
     */
    @GetMapping("/contracts")
    public ResponseEntity<List<ProductDto>> contracts() {
        return ResponseEntity.ok(productServiceClient.fetchProducts());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "aiservice"));
    }

    @ExceptionHandler(RecipeValidationException.class)
    public ResponseEntity<Map<String, String>> handleRecipeValidationException(
            RecipeValidationException exception) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ProductServiceException.class)
    public ResponseEntity<Map<String, String>> handleProductServiceException(
            ProductServiceException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", exception.getMessage()));
    }
}

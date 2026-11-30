package se.edugrade.aiservice.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.service.AiService;
import se.edugrade.aiservice.service.ProductFilter;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

    private final AiService aiService;
    private final ProductServiceClient productServiceClient;
    private final ProductFilter productFilter;

    public AiController(AiService aiService, ProductServiceClient productServiceClient, ProductFilter productFilter) {
        this.aiService = aiService;
        this.productServiceClient = productServiceClient;
        this.productFilter = productFilter;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        if (!request.isStudentMode()) {
            request.setContext(withProductList(request.getContext(), request.getPreferences()));
        }
        long start = System.nanoTime();
        ChatResponse response = aiService.chat(request);
        log.info("AI-svar efter {} ms", (System.nanoTime() - start) / 1_000_000);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/recipes")
    public ResponseEntity<?> recipes(@Valid @RequestBody ChatRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        if (!request.isStudentMode()) {
            request.setContext(withProductList(request.getContext(), request.getPreferences()));
        }

        long start = System.nanoTime();
        var recipe = request.isStudentMode() ? aiService.generateHomeRecipe(request) : aiService.generateRecipe(request);
        log.info("AI-recept efter {} ms", (System.nanoTime() - start) / 1_000_000);
        return ResponseEntity.ok(recipe);
    }
    /*
     * CLOUD CODE
     * Lägger avtalslistan från product-service först i underlaget,
     * följd av eventuellt underlag som skickats med i anropet.
     * Produkter som inte passar valda kostpreferenser tas bort först (ProductFilter).
     */
    private String withProductList(String requestContext, List<String> preferences) {
        List<ProductDto> products = productServiceClient.fetchProducts();
        if (products.isEmpty()) {
            var error = new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ladda upp en avtalslista i Produktlista först.");
            error.getBody().setProperty("code", "PRODUCT_LIST_REQUIRED");
            throw error;
        }

        List<ProductDto> filtered = productFilter.filter(products, preferences);
        String section;
        if (filtered.isEmpty()) {
            // Ger AI:ns felformat, inte PRODUCT_LIST_REQUIRED, som bara gäller en tom avtalslista
            section = "Avtalslista: inga produkter i avtalslistan passar valda kostpreferenser.";
        } else {
            String productList = filtered.stream()
                    .map(p -> p.articleNumber() + ";" + p.articleName() + ";" + p.unit())
                    .collect(Collectors.joining("\n"));
            section = "Avtalslista (artikelnummer;namn;enhet). Använd endast dessa produkter:\n" + productList;
        }
        log.info("Avtalslista till AI: {} av {} produkter, {} byte, kostpreferenser {}",
                filtered.size(), products.size(), section.getBytes(StandardCharsets.UTF_8).length,
                preferences == null ? List.of() : preferences);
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

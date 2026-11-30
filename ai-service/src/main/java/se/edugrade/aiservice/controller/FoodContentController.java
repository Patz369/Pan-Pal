package se.edugrade.aiservice.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.edugrade.aiservice.client.SpoonacularClient;
import se.edugrade.aiservice.dto.FoodTextResponse;

@RestController
@RequestMapping("/api/food")
public class FoodContentController {

    private final SpoonacularClient spoonacularClient;

    public FoodContentController(SpoonacularClient spoonacularClient) {
        this.spoonacularClient = spoonacularClient;
    }

    @GetMapping("/trivia")
    public ResponseEntity<FoodTextResponse> trivia() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(spoonacularClient.randomTrivia());
    }

    @GetMapping("/jokes")
    public ResponseEntity<FoodTextResponse> jokes() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(spoonacularClient.randomJoke());
    }
}

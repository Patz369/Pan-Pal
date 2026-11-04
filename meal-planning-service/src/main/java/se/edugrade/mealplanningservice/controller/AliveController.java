package se.edugrade.mealplanningservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alive")
public class AliveController {

    @GetMapping("/ping")
    public String ping() {
        return "meal-planning-service is running";
    }
}

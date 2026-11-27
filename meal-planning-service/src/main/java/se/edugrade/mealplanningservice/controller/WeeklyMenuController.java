package se.edugrade.mealplanningservice.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.edugrade.mealplanningservice.dto.SaveWeeklyMenuRequest;
import se.edugrade.mealplanningservice.dto.WeeklyMenuResponse;
import se.edugrade.mealplanningservice.model.WeeklyMenu;
import se.edugrade.mealplanningservice.repository.WeeklyMenuRepository;
import se.edugrade.mealplanningservice.service.WeeklyMenuService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/weekly-menus")
public class WeeklyMenuController {

    private final WeeklyMenuService weeklyMenuService;

    public WeeklyMenuController(WeeklyMenuService weeklyMenuService) {
        this.weeklyMenuService = weeklyMenuService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeeklyMenuResponse createWeeklyMenu(
            @Valid @RequestBody SaveWeeklyMenuRequest request,
            Principal principal
    ) {
        return weeklyMenuService.createWeeklyMenu(request, principal.getName());
    }

    @GetMapping
    public List<WeeklyMenuResponse> getWeeklyMenus(Principal principal) {
        return weeklyMenuService.getWeeklyMenus(principal.getName());
    }


    @GetMapping("/{id}")
    public WeeklyMenuResponse getWeeklyMenu(@PathVariable Long id, Principal principal) {
        return weeklyMenuService.getWeeklyMenu(id, principal.getName());
    }

    @PutMapping("/{id}")
    public WeeklyMenuResponse updateWeeklyMenu(
            @PathVariable Long id,
            @Valid @RequestBody SaveWeeklyMenuRequest request,
            Principal principal
    ) {
        return weeklyMenuService.updateWeeklyMenu(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWeeklyMenu(@PathVariable Long id, Principal principal) {
        weeklyMenuService.deleteWeeklyMenu(id, principal.getName());
    }
}

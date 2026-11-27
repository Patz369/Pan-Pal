package se.edugrade.mealplanningservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.edugrade.mealplanningservice.dto.SaveWeeklyMenuRequest;
import se.edugrade.mealplanningservice.dto.WeeklyMenuResponse;
import se.edugrade.mealplanningservice.model.*;
import se.edugrade.mealplanningservice.repository.RecipeRepository;
import se.edugrade.mealplanningservice.repository.WeeklyMenuRepository;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class WeeklyMenuService {

    private final WeeklyMenuRepository weeklyMenuRepository;
    private final RecipeRepository recipeRepository;

    public WeeklyMenuService(
            WeeklyMenuRepository weeklyMenuRepository,
            RecipeRepository recipeRepository
    ) {
        this.weeklyMenuRepository = weeklyMenuRepository;
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public List<WeeklyMenuResponse> getWeeklyMenus(String createdBy) {
        List<WeeklyMenuResponse> responses = new ArrayList<>();

        for (WeeklyMenu menu:
        weeklyMenuRepository.findByCreatedByOrderByWeekStartDateDesc(createdBy)) {
            responses.add(toResponse(menu, createdBy));
        }
        return responses;
    }

    @Transactional
    public WeeklyMenuResponse createWeeklyMenu(SaveWeeklyMenuRequest request, String createdBy) {
        validateRequest(request);

        MenuTheme theme = request.theme();
        if (theme == null) {
            theme = MenuTheme.CLASSIC;
        }

        WeeklyMenu menu = new WeeklyMenu(request.name(), request.weekStartDate(), createdBy);
        menu.updateDetails(request.name(), request.weekStartDate(), theme, request.note());

        fillSlots(menu, request, createdBy);

        WeeklyMenu savedMenu = weeklyMenuRepository.save(menu);
        return toResponse(savedMenu, createdBy);
    }

    @Transactional(readOnly = true)
    public WeeklyMenuResponse getWeeklyMenu(Long id, String createdBy) {
        WeeklyMenu menu = findWeeklyMenu(id, createdBy);
        return toResponse(menu, createdBy);
    }

    @Transactional
    public WeeklyMenuResponse updateWeeklyMenu(
            Long id,
            SaveWeeklyMenuRequest request,
            String createdBy
    ) {
        WeeklyMenu menu = findWeeklyMenu(id, createdBy);
        validateRequest(request);

        MenuTheme theme = request.theme();
        if (theme == null) {
            theme = menu.getTheme();
        }

        menu.updateDetails(request.name(), request.weekStartDate(), theme, request.note());
        fillSlots(menu, request, createdBy);

        return toResponse(menu, createdBy);
    }

    @Transactional
    public void deleteWeeklyMenu(Long id, String createdBy) {
        WeeklyMenu menu = findWeeklyMenu(id, createdBy);
        weeklyMenuRepository.delete(menu);
    }

    private WeeklyMenu findWeeklyMenu(Long id, String createdBy) {
        return weeklyMenuRepository.findByIdAndCreatedBy(id, createdBy)
                .orElseThrow(() -> new RecipeSaveException(
                        HttpStatus.NOT_FOUND,
                        "WEEKLY_MENU_NOT_FOUND",
                        "Matsedeln finns inte."
                ));
    }

    private void validateRequest(SaveWeeklyMenuRequest request) {
        if (request.weekStartDate().getDayOfWeek() != DayOfWeek.MONDAY) {
            throw invalidWeeklyMenu("Veckans startdatum måste vara en måndag.");
        }

        Set<String> seenSlots = new HashSet<>();

        for (SaveWeeklyMenuRequest.SlotRequest slot : request.slots()) {
            String slotKey = slot.dayOfWeek().name() + "-" + slot.mealType().name();

            if (!seenSlots.add(slotKey)) {
                throw invalidWeeklyMenu("Samma dag och måltid får bara anges en gång.");
            }

            if (slot.recipeId() != null
                    && slot.customText() != null
                    && !slot.customText().isBlank()) {
                throw invalidWeeklyMenu("En måltidsruta kan innehålla ett recept eller egen text.");
            }
        }
    }

    private void fillSlots(WeeklyMenu menu, SaveWeeklyMenuRequest request, String createdBy) {
        for (MealSlot slot : menu.getSlots()) {
            boolean hasContent = false;

            for (SaveWeeklyMenuRequest.SlotRequest input : request.slots()) {
                if (slot.getDayOfWeek() == input.dayOfWeek()
                        && slot.getMealType() == input.mealType()) {
                    if (input.recipeId() != null) {
                        setSlotRecipe(slot, input, createdBy);
                        hasContent = true;
                    } else if (input.customText() != null && !input.customText().isBlank()) {
                        slot.setCustomText(input.customText());
                        hasContent = true;
                    }

                    break;
                }
            }

            if (!hasContent) {
                slot.clear();
            }
        }
    }

    private void setSlotRecipe(
            MealSlot slot,
            SaveWeeklyMenuRequest.SlotRequest input,
            String createdBy
    ) {
        boolean sameRecipe = input.recipeId().equals(slot.getRecipeId());
        String displayName = input.displayName();

        if (sameRecipe) {
            if (displayName == null || displayName.isBlank()) {
                displayName = slot.getDisplayName();
            }
        } else {
            Recipe recipe = recipeRepository.findByIdAndCreatedBy(input.recipeId(), createdBy)
                    .filter(candidate -> candidate.getStatus() == RecipeStatus.SAVED)
                    .orElseThrow(() -> new RecipeSaveException(
                            HttpStatus.NOT_FOUND,
                            "RECIPE_NOT_FOUND",
                            "Receptet finns inte."
                    ));
            if (displayName == null || displayName.isBlank()) {
                displayName = recipe.getName();
            }
        }

        slot.setRecipe(input.recipeId(), displayName, input.description());
    }


    private RecipeSaveException invalidWeeklyMenu(String message) {
        return new RecipeSaveException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                message
        );
    }

    private WeeklyMenuResponse toResponse(WeeklyMenu menu, String createdBy) {
        List<WeeklyMenuResponse.SlotResponse> slots = new ArrayList<>();

        for (MealSlot slot : menu.getSlots()) {
            Long recipeId = slot.getRecipeId();
            boolean recipeMissing = recipeId != null
                    && recipeRepository.findByIdAndCreatedBy(recipeId, createdBy).isEmpty();

            slots.add(new WeeklyMenuResponse.SlotResponse(
                    slot.getDayOfWeek(),
                    slot.getMealType(),
                    recipeId,
                    slot.getCustomText(),
                    slot.getDisplayName(),
                    slot.getDescription(),
                    recipeMissing
            ));
        }

        return new WeeklyMenuResponse(
                menu.getId(),
                menu.getName(),
                menu.getWeekStartDate(),
                menu.getTheme(),
                menu.getNote(),
                slots
        );
    }
}
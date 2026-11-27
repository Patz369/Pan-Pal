package se.edugrade.mealplanningservice.dto;

import se.edugrade.mealplanningservice.model.MealSlot;
import se.edugrade.mealplanningservice.model.MenuTheme;

import java.util.List;
import java.time.DayOfWeek;
import java.time.LocalDate;

public record WeeklyMenuResponse (
        Long id,
        String name,
        LocalDate weekStartDate,
        MenuTheme theme,
        String note,
        List<SlotResponse> slots
) {
    public record SlotResponse(
            DayOfWeek dayOfWeek,
            MealSlot.MealType mealType,
            Long recipeId,
            String customText,
            String displayName,
            String description,
            boolean recipeMissing
    ) {
    }
}

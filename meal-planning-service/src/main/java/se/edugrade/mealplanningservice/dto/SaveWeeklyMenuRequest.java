package se.edugrade.mealplanningservice.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import se.edugrade.mealplanningservice.model.MealSlot;
import se.edugrade.mealplanningservice.model.MenuTheme;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public record SaveWeeklyMenuRequest (
        @NotBlank @Size(max = 255) String name,
        @NotNull LocalDate weekStartDate,
        MenuTheme theme,
        @Size(max = 255) String note,
        @NotNull @Size(max = 14) List<@NotNull @Valid SlotRequest> slots
) {
    public record SlotRequest(
            @NotNull DayOfWeek dayOfWeek,
            @NotNull MealSlot.MealType mealType,
            @Positive Long recipeId,
            @Size(max = 255) String customText,
            @Size(max = 255) String displayName,
            @Size(max = 255) String description
    ) {

    }

}

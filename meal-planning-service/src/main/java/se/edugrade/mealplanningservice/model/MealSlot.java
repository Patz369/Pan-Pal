package se.edugrade.mealplanningservice.model;

import lombok.Getter;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.DayOfWeek;

@Embeddable
@Getter
public class MealSlot {

    public enum MealType {
        LUNCH,
        DINNER
    }

    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;

    @Enumerated(EnumType.STRING)
    private MealType mealType;

    private Long recipeId;
    private String customText;
    private String displayName;
    private String description;

    protected MealSlot() {
    }

    public MealSlot(DayOfWeek dayOfWeek, MealType mealType) {
        this.dayOfWeek = dayOfWeek;
        this.mealType = mealType;
    }

    public void setRecipe(Long recipeId, String displayName, String description) {
        clear();
        this.recipeId = recipeId;
        this.displayName = displayName;
        this.description = description;
    }

    public void setCustomText(String customText) {
        clear();
        this.customText = customText;
    }

    public void clear() {
        recipeId = null;
        customText = null;
        displayName = null;
        description = null;
    }
}

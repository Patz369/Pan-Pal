package se.edugrade.mealplanningservice.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
public class WeeklyMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private LocalDate weekStartDate;

    @Enumerated(EnumType.STRING)
    private MenuTheme theme = MenuTheme.CLASSIC;

    private String note;
    private String createdBy;

    @ElementCollection
    @CollectionTable(name = "weekly_menu_slot", joinColumns = @JoinColumn(name = "weekly_menu_id"))
    private List<MealSlot> slots = new ArrayList<>();

    protected WeeklyMenu() {
    }

    public WeeklyMenu(String name, LocalDate weekStartDate, String createdBy) {
        this.name = name;
        this.weekStartDate = weekStartDate;
        this.createdBy = createdBy;

        for (DayOfWeek day : DayOfWeek.values()) {
            slots.add(new MealSlot(day, MealSlot.MealType.LUNCH));
            slots.add(new MealSlot(day, MealSlot.MealType.DINNER));
        }
    }

    public List<MealSlot> getSlots() {
        return List.copyOf(slots);
    }

    public void updateDetails(String name, LocalDate weekStartDate, MenuTheme theme, String note) {
        this.name = name;
        this.weekStartDate = weekStartDate;
        this.theme = theme;
        this.note = note;
    }
}

package se.edugrade.mealplanningservice.model;

/**
 * Kostpreferenserna som kan skickas med ett receptförslag.
 * Värdet (value) är samma ord som frontendens kryssrutor skickar.
 */
public enum DietPreference {
    VEGETARISK("vegetarisk"),
    VEGANSK("vegansk"),
    GLUTENFRI("glutenfri"),
    LAKTOSFRI("laktosfri");

    private final String value;

    DietPreference(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}

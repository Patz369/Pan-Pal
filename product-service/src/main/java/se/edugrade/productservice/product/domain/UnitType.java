package se.edugrade.productservice.product.domain;

public enum UnitType {
    KILOGRAM("kg"),
    LITER("L"),
    STYCK("st");

    private final String abbreviation;

    UnitType(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    /*
     * Tolkar kolumnen "Enhet" i avtalslistan
     */
    public static UnitType from(String value) {
        for (UnitType type : values()) {
            if (type.abbreviation.equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown unit: " + value);
    }
}

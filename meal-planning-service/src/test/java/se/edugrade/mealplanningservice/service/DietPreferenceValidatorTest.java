package se.edugrade.mealplanningservice.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DietPreferenceValidatorTest {

    private final DietPreferenceValidator validator = new DietPreferenceValidator();

    @Test
    @DisplayName("Giltiga preferenser godkänns och returneras trimmade och i gemener")
    void acceptsKnownPreferences() {
        List<String> validated = validator.validate(List.of(" Vegetarisk ", "GLUTENFRI"));

        assertThat(validated).containsExactly("vegetarisk", "glutenfri");
    }

    @Test
    @DisplayName("Utan preferenser returneras en tom lista")
    void acceptsNullAndEmptyList() {
        assertThat(validator.validate(null)).isEmpty();
        assertThat(validator.validate(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Okänd preferens avvisas med 400 och de giltiga värdena listas")
    void rejectsUnknownPreference() {
        assertThatThrownBy(() -> validator.validate(List.of("vegetarisk", "glass")))
                .isInstanceOf(RecipeSaveException.class)
                .satisfies(thrown -> {
                    RecipeSaveException exception = (RecipeSaveException) thrown;
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(exception.getCode()).isEqualTo("UNKNOWN_DIET_PREFERENCE");
                    assertThat(exception.getMessage())
                            .contains("glass")
                            .contains("vegetarisk, vegansk, glutenfri, laktosfri");
                });
    }

    @Test
    @DisplayName("Samma preferens får bara anges en gång")
    void rejectsDuplicatePreference() {
        assertThatThrownBy(() -> validator.validate(List.of("vegansk", "Vegansk")))
                .isInstanceOf(RecipeSaveException.class)
                .satisfies(thrown -> {
                    RecipeSaveException exception = (RecipeSaveException) thrown;
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(exception.getCode()).isEqualTo("DUPLICATE_DIET_PREFERENCE");
                });
    }

    @Test
    @DisplayName("Tom preferens avvisas")
    void rejectsBlankPreference() {
        assertThatThrownBy(() -> validator.validate(List.of("  ")))
                .isInstanceOf(RecipeSaveException.class)
                .satisfies(thrown -> {
                    RecipeSaveException exception = (RecipeSaveException) thrown;
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(exception.getCode()).isEqualTo("INVALID_DIET_PREFERENCE");
                });
    }
}

package se.edugrade.mealplanningservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import se.edugrade.mealplanningservice.model.DietPreference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Kontrollerar kostpreferenserna innan de skickas vidare till ai-service.
 * Bara värdena i DietPreference godkänns, och samma värde får bara anges en gång.
 */
@Component
public class DietPreferenceValidator {

    private static final List<String> ALLOWED_VALUES = Arrays.stream(DietPreference.values())
            .map(DietPreference::getValue)
            .toList();

    /**
     * Returnerar preferenserna trimmade och i gemener.
     * Kastar RecipeSaveException (400) om ett värde saknas, är okänt eller anges två gånger.
     */
    public List<String> validate(List<String> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            return List.of();
        }

        List<String> validated = new ArrayList<>();
        for (String preference : preferences) {
            if (preference == null || preference.isBlank()) {
                throw invalid("INVALID_DIET_PREFERENCE", "En kostpreferens saknar värde.");
            }

            String value = preference.trim().toLowerCase(Locale.ROOT);
            if (!ALLOWED_VALUES.contains(value)) {
                throw invalid("UNKNOWN_DIET_PREFERENCE",
                        "Okänd kostpreferens: " + preference.trim() + ". Giltiga värden är "
                                + String.join(", ", ALLOWED_VALUES) + ".");
            }
            if (validated.contains(value)) {
                throw invalid("DUPLICATE_DIET_PREFERENCE",
                        "Kostpreferensen " + value + " angavs flera gånger.");
            }
            validated.add(value);
        }
        return List.copyOf(validated);
    }

    private static RecipeSaveException invalid(String code, String message) {
        return new RecipeSaveException(HttpStatus.BAD_REQUEST, code, message);
    }
}

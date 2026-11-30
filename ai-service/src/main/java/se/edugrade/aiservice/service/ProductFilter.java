package se.edugrade.aiservice.service;

import org.springframework.stereotype.Component;
import se.edugrade.aiservice.dto.ProductDto;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Tar bort produkter ur avtalslistan som inte passar användarens kostpreferenser,
 * innan listan skickas till AI-modellen. Reglerna står i docs/contracts/recipe.md
 * under "Filtrering av avtalslistan".
 *
 * Filtret arbetar i tre lager: kategori, allergen och produktnamn.
 * Förbrukningsvaror tas alltid bort.
 */
@Component
public class ProductFilter {

    private static final Set<String> MEAT_AND_FISH_CATEGORIES = Set.of(
            "Nötkött", "Lamm", "Kyckling", "Fläskkött", "Viltkött",
            "Chark och färdig produkt", "Fisk och skaldjur");
    private static final Set<String> DAIRY_AND_EGG_CATEGORIES = Set.of(
            "Mejeri", "Mejeri storhushåll", "Mejeri och ost", "Ägg");

    private static final Set<String> SEAFOOD_ALLERGENS = Set.of("Fisk", "Kräftdjur", "Blötdjur");
    private static final Set<String> DAIRY_AND_EGG_ALLERGENS = Set.of("Mjölk", "Ägg");
    private static final Set<String> GLUTEN_ALLERGENS = Set.of("Spannmål som innehåller gluten");
    private static final Set<String> MILK_ALLERGENS = Set.of("Mjölk");

    // Kött är inget allergen och buljongerna ligger i kategorin "Buljong och fond", så de fångas på namnet
    private static final Pattern MEAT_STOCK = Pattern.compile("(?iU)^(kött|kyckling|ox|kalv)(buljong|fond)\\b");
    // Bara produkten "Honung", inte t.ex. "Honungsmelon"
    private static final Pattern HONEY = Pattern.compile("(?iU)^honung\\b");

    public List<ProductDto> filter(List<ProductDto> products, List<String> preferences) {
        List<String> selected = preferences == null ? List.of() : preferences;
        return products.stream()
                .filter(product -> !isNotFood(product))
                .filter(product -> selected.stream().allMatch(preference -> allowed(product, preference)))
                .toList();
    }

    private boolean allowed(ProductDto product, String preference) {
        return switch (preference) {
            case "vegetarisk" -> !isMeatOrFish(product);
            case "vegansk" -> !isMeatOrFish(product) && !isDairyOrEgg(product) && !matches(HONEY, product);
            // Spår räknas för glutenfri, eftersom även spår spelar roll vid celiaki
            case "glutenfri" -> !hasAllergen(product, GLUTEN_ALLERGENS, true);
            // Laktosfri tolkas som allergenet Mjölk (se docs/contracts/product.md)
            case "laktosfri" -> !hasAllergen(product, MILK_ALLERGENS, false);
            // Okända värden stoppas redan av valideringen i ChatRequest
            default -> true;
        };
    }

    private boolean isMeatOrFish(ProductDto product) {
        return MEAT_AND_FISH_CATEGORIES.contains(product.productCategory())
                || hasAllergen(product, SEAFOOD_ALLERGENS, false)
                || matches(MEAT_STOCK, product);
    }

    private boolean isDairyOrEgg(ProductDto product) {
        return DAIRY_AND_EGG_CATEGORIES.contains(product.productCategory())
                || hasAllergen(product, DAIRY_AND_EGG_ALLERGENS, false);
    }

    private boolean isNotFood(ProductDto product) {
        return product.allergens() != null && "NOT_FOOD".equals(product.allergens().status());
    }

    private boolean hasAllergen(ProductDto product, Set<String> allergens, boolean includeTraces) {
        ProductDto.Allergens declared = product.allergens();
        if (declared == null) {
            return false;
        }
        boolean contains = declared.contains() != null && declared.contains().stream().anyMatch(allergens::contains);
        boolean traces = includeTraces && declared.mayContain() != null
                && declared.mayContain().stream().anyMatch(allergens::contains);
        return contains || traces;
    }

    private boolean matches(Pattern pattern, ProductDto product) {
        return product.articleName() != null && pattern.matcher(product.articleName()).find();
    }
}

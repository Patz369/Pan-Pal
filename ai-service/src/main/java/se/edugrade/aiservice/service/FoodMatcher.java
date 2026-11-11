package se.edugrade.aiservice.service;

import org.springframework.stereotype.Component;
import se.edugrade.aiservice.dto.LivsmedelsverketFoodDto;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Försöker matcha våra produktnamn mot Livsmedelsverkets livsmedelsnamn.
 *
 * Matchningen är best-effort: exakt namn först, sedan ordöverlapp.
 * För produktion kan en manuell koppling mellan artikelnummer och
 * livsmedelsnummer vara säkrare.
 */
@Component
public class FoodMatcher {

    private static final Set<String> STOPWORDS = Set.of(
            "kyld", "kylda", "fryst", "frysta", "farsk", "farska",
            "kokt", "kokta", "tillagad", "tillagade",
            "ca", "st", "kg", "g", "l", "dl", "msk", "tsk"
    );

    public Optional<LivsmedelsverketFoodDto> findBestMatch(
            String productName, List<LivsmedelsverketFoodDto> foods) {

        if (productName == null || productName.isBlank() || foods == null || foods.isEmpty()) {
            return Optional.empty();
        }

        Set<String> productTokens = tokens(productName);
        if (productTokens.isEmpty()) {
            return Optional.empty();
        }

        return foods.stream()
                .map(food -> new ScoredFood(food, score(productTokens, tokens(food.namn()))))
                .filter(scored -> scored.score() > 0)
                .max(Comparator.comparingInt(ScoredFood::score))
                .map(ScoredFood::food);
    }

    private int score(Set<String> productTokens, Set<String> foodTokens) {
        long matches = productTokens.stream()
                .filter(productToken -> foodTokens.stream()
                        .anyMatch(foodToken -> tokenMatches(productToken, foodToken)))
                .count();

        if (matches == 0) {
            return 0;
        }

        if (matches == productTokens.size()) {
            return 1000 + (int) matches;
        }

        return (int) (matches * 100) - (productTokens.size() - (int) matches);
    }

    private boolean tokenMatches(String a, String b) {
        return a.equals(b)
                || (a.length() >= 5 && b.length() >= 5
                && (a.startsWith(b) || b.startsWith(a)));
    }

    private Set<String> tokens(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();

        return Arrays.stream(normalized.split("\\s+"))
                .filter(token -> !token.isBlank())
                .filter(token -> !STOPWORDS.contains(token))
                .collect(Collectors.toSet());
    }

    private record ScoredFood(LivsmedelsverketFoodDto food, int score) {
    }
}

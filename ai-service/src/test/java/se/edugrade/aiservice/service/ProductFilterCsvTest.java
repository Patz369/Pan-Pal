package se.edugrade.aiservice.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import se.edugrade.aiservice.dto.ProductDto;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Kör ProductFilter mot projektets riktiga avtalslista i product-service.
 * Byts listan ut säger testet till om en köttprodukt skulle slinka igenom till AI:n.
 * Allergenerna tolkas som product-service gör (ProductResource.Allergens).
 */
class ProductFilterCsvTest {

    private static final Path CSV = Path.of("../product-service/src/main/resources/avtalslista.csv");
    private static final String TRACE_SUFFIX = " (kan innehålla spår)";

    private static List<ProductDto> products;
    private final ProductFilter filter = new ProductFilter();

    @BeforeAll
    static void readCsv() throws IOException {
        assumeTrue(Files.exists(CSV), "Avtalslistan finns inte i " + CSV.toAbsolutePath());
        List<String> lines = Files.readAllLines(CSV, StandardCharsets.UTF_8);
        List<String> header = split(lines.get(0).replace("﻿", ""));
        Map<String, Integer> column = new HashMap<>();
        for (int i = 0; i < header.size(); i++) column.put(header.get(i), i);

        products = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) continue;
            List<String> cells = split(line);
            String category = cells.get(column.get("Kategori"));
            String allergens = cells.get(column.get("Allergener (EU 14, utifrån projektets ingrediensdata)"));
            products.add(new ProductDto(cells.get(column.get("Benämning")), cells.get(column.get("Artikelnummer")),
                    category.isBlank() ? "Förbrukningsvaror" : category, cells.get(column.get("Enhet")),
                    BigDecimal.ONE, BigDecimal.ONE, allergens(category, allergens)));
        }
    }

    @Test
    void veganskSkickarIngetKottFiskMejeriAggEllerHonung() {
        List<String> vegan = names(filter.filter(products, List.of("vegansk")));

        assertThat(names(products)).contains("Köttbuljong", "Kycklingbuljong", "Oxfond", "Kalvfond", "Honung",
                "Fiskfond", "Skaldjursfond", "Ostronsås", "Falukorv", "Honungsmelon", "Smörbönor", "Kokosgrädde",
                "Grönsaksbuljong");
        assertThat(vegan).doesNotContain("Köttbuljong", "Kycklingbuljong", "Oxfond", "Kalvfond", "Honung",
                "Fiskfond", "Skaldjursfond", "Ostronsås", "Falukorv");
        assertThat(vegan).contains("Honungsmelon", "Smörbönor", "Kokosgrädde", "Grönsaksbuljong");
        assertThat(filter.filter(products, List.of("vegansk")))
                .noneMatch(p -> Arrays.asList("Nötkött", "Lamm", "Kyckling", "Fläskkött", "Viltkött",
                        "Chark och färdig produkt", "Fisk och skaldjur", "Mejeri", "Mejeri storhushåll",
                        "Mejeri och ost", "Ägg").contains(p.productCategory()))
                .noneMatch(p -> p.allergens().contains().stream()
                        .anyMatch(a -> List.of("Mjölk", "Ägg", "Fisk", "Kräftdjur", "Blötdjur").contains(a)));
    }

    @Test
    void vegetariskBehallerMejeriMenInteKott() {
        List<ProductDto> vegetarian = filter.filter(products, List.of("vegetarisk"));

        assertThat(vegetarian).anyMatch(p -> p.productCategory().equals("Mejeri"));
        assertThat(names(vegetarian)).doesNotContain("Köttbuljong", "Oxfond", "Falukorv", "Fisksås");
    }

    @Test
    void forbrukningsvarorSkickasAldrigOchFiltretMinskarListan() {
        List<ProductDto> none = filter.filter(products, List.of());
        List<ProductDto> vegan = filter.filter(products, List.of("vegansk"));

        assertThat(none).noneMatch(p -> "NOT_FOOD".equals(p.allergens().status()));
        assertThat(vegan.size()).isLessThan(none.size());
        System.out.printf("Avtalslista: %d produkter, %d utan förbrukningsvaror, %d veganska%n",
                products.size(), none.size(), vegan.size());
    }

    private static List<String> names(List<ProductDto> list) {
        return list.stream().map(ProductDto::articleName).toList();
    }

    private static ProductDto.Allergens allergens(String category, String declaration) {
        if (category.isBlank() || declaration.equals("Ej livsmedel")) {
            return new ProductDto.Allergens("NOT_FOOD", List.of(), List.of());
        }
        if (declaration.isBlank() || declaration.equals("Okänt")) {
            return new ProductDto.Allergens("UNKNOWN", List.of(), List.of());
        }
        if (declaration.equals("Inga EU-14 angivna i projektets ingrediensdata")) {
            return new ProductDto.Allergens("NONE_DECLARED", List.of(), List.of());
        }
        List<String> contains = new ArrayList<>();
        List<String> mayContain = new ArrayList<>();
        for (String entry : declaration.split(";")) {
            String allergen = entry.strip();
            if (allergen.endsWith(TRACE_SUFFIX)) {
                mayContain.add(allergen.substring(0, allergen.length() - TRACE_SUFFIX.length()));
            } else {
                contains.add(allergen);
            }
        }
        return new ProductDto.Allergens("DECLARED", contains, mayContain);
    }

    // Delar en CSV-rad på semikolon, utom inuti citattecken (näringsvärdena är JSON i citattecken)
    private static List<String> split(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cell.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ';' && !quoted) {
                cells.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(c);
            }
        }
        cells.add(cell.toString());
        return cells;
    }
}

package se.edugrade.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * Ett näringsvärde från Livsmedelsverkets API.
 *
 * Värdet avser 100 gram ätlig del.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LivsmedelsverketNutritionDto(
        String namn,
        String euroFIRkod,
        String forkortning,
        BigDecimal varde,
        String enhet,
        Integer viktGram,
        String matrisenhet
) {
}

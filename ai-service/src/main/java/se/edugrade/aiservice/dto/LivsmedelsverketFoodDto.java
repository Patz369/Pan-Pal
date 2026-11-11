package se.edugrade.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Ett livsmedel från Livsmedelsverkets livsmedelsdatabas.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LivsmedelsverketFoodDto(
        int nummer,
        String namn
) {
}

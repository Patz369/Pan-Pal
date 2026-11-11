package se.edugrade.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Svar från Livsmedelsverkets lista över livsmedel.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LivsmedelsverketFoodPageDto(
        Meta meta,
        List<LivsmedelsverketFoodDto> livsmedel
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Meta(
            int totalRecords,
            int offset,
            int limit,
            int count
    ) {
    }
}

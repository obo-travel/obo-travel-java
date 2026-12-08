package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.util.List;

/**
 * One place that matches. {@code type} is city, hotel, airport, landmark, region or neighbourhood.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record DestinationCandidate(
        String destinationId,
        String name,
        String type,
        String city,
        String region,
        String country,
        String countryCode,
        List<String> aliases,
        Double latitude,
        Double longitude,
        BigDecimal distanceKm,
        Double confidence,
        Integer hotelCount,
        String searchUrl,
        String hotelId,
        BigDecimal stars) {
}

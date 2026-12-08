package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

/**
 * The result of {@code list_brand_hotels}.
 *
 * <p>Every field may be null. Unknown fields are ignored; {@code raw()} keeps
 * the whole structured answer, so new server fields can be read from it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record BrandHotels(
        Brand brand,
        String threshold,
        Money fromPrice,
        List<Region> regions,
        List<Country> countries,
        List<BrandHotel> hotels,
        String url,
        String currency,
        @JacksonInject(value = "obo-travel.raw", useInput = OptBoolean.FALSE) JsonNode raw) {
    /** The brand. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Brand(
            String name,
            String slug,
            String family,
            Integer hotelsOnObo,
            Integer countries,
            Boolean hasWorldwidePage,
            String worldwidePageUrl,
            String indexUrl) {
    }

    /** One region of a brand. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Region(
            String region,
            String label,
            Integer hotels,
            Integer countries,
            Money fromPrice) {
    }

    /** One country of a brand. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Country(
            String code,
            String name,
            String region,
            Integer hotels,
            Money fromPrice,
            JsonNode cities,
            String url) {
    }

    /** One hotel of a brand. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record BrandHotel(
            String url,
            Money price) {
    }
}

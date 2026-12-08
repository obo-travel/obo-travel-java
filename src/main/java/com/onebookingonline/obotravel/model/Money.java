package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * An amount in a currency.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Money(
        BigDecimal amount,
        String currency) {
    /** Prints the amount and the currency, such as {@code 300 USD}. */
    public String text() {
        String a = amount == null ? "" : amount.stripTrailingZeros().toPlainString();
        return currency == null || currency.isEmpty() ? a : (a + " " + currency).strip();
    }
}

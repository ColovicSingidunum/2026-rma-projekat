package com.selfstorage.rma.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pomoćnik koji formatira iznose u evrima.
 */
public final class Money {

    private Money() {
    }

    public static String format(BigDecimal value) {
        if (value == null) {
            return "-";
        }
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString() + " €";
    }
}

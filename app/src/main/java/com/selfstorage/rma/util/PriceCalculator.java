package com.selfstorage.rma.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pomoćnik za izračunavanje cena zakupa, uključujući popust zasnovan na trajanju.
 * Duži zakupi dobijaju veću stopu popusta.
 */
public final class PriceCalculator {

    private PriceCalculator() {
    }

    /**
     * Vraća stopu popusta za zadato trajanje zakupa.
     *
     * @param months broj meseci zakupa
     * @return 0.10 za 12+ meseci, 0.05 za 6+ meseci, u suprotnom nula
     */
    public static BigDecimal discountRate(int months) {
        if (months >= 12) {
            return new BigDecimal("0.10");
        }
        if (months >= 6) {
            return new BigDecimal("0.05");
        }
        return BigDecimal.ZERO;
    }

    public static BigDecimal base(BigDecimal monthly, int months) {
        return monthly.multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal total(BigDecimal monthly, int months) {
        BigDecimal base = base(monthly, months);
        BigDecimal rate = discountRate(months);
        return base.multiply(BigDecimal.ONE.subtract(rate)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal discountAmount(BigDecimal monthly, int months) {
        return base(monthly, months).subtract(total(monthly, months));
    }
}

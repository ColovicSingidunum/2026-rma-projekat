package com.selfstorage.rma.data.local;

import androidx.room.TypeConverter;

import java.math.BigDecimal;

/**
 * Room konverteri tipova za čuvanje {@link BigDecimal} vrednosti kao stringova.
 */
public class Converters {

    @TypeConverter
    public static String fromBigDecimal(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    @TypeConverter
    public static BigDecimal toBigDecimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}

package com.selfstorage.rma.util;

/**
 * Pomoćnik za formatiranje ISO stringova datuma/vremena za prikaz, sa vraćanjem "-".
 */
public final class DateUtil {

    private DateUtil() {
    }

    public static String date(String iso) {
        if (iso == null) {
            return "-";
        }
        return iso.length() >= 10 ? iso.substring(0, 10) : iso;
    }

    public static String dateTime(String iso) {
        if (iso == null) {
            return "-";
        }
        if (iso.length() >= 16) {
            return iso.substring(0, 10) + " " + iso.substring(11, 16);
        }
        return iso;
    }
}

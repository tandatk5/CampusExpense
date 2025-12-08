package com.example.campusexpense.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtils {
    private static final double USD_TO_VND = 26000.0;

    private CurrencyUtils() {}

    public static double toDisplay(double amountInUsd, Locale locale) {
        if (isVietnamese(locale)) {
            return amountInUsd * USD_TO_VND;
        }
        return amountInUsd;
    }

    public static double toStorage(double amountEntered, Locale locale) {
        if (isVietnamese(locale)) {
            return amountEntered / USD_TO_VND;
        }
        return amountEntered;
    }

    public static NumberFormat currencyFormat(Locale locale) {
        return NumberFormat.getCurrencyInstance(locale);
    }

    private static boolean isVietnamese(Locale locale) {
        return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
    }
}


package ru.aeroshield.app.eco;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Shared validation for ledger inputs and summaries, independent of Android. */
public final class EcoRules {
    private EcoRules() {}
    public static final int MAX_COUNT = 100000;
    public static final double A4_KG = 0.0049896;
    private static final double[] LITRES = {.33, .5, 1, 1.5, 2, 5};
    private static final int[] GRAMS = {12, 18, 28, 35, 45, 95};

    public static Double amount(String input, boolean kilograms) {
        String value = input.trim().replace(',', '.');
        if (!value.matches(kilograms ? "[0-9]+(\\.[0-9]{1,2})?" : "[0-9]+")) return null;
        try {
            double n = Double.parseDouble(value);
            return Double.isFinite(n) && n >= 0 && n <= MAX_COUNT ? n : null;
        } catch (NumberFormatException ignored) { return null; }
    }

    public static double rounded(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static int bottleCount(String input) {
        Double n = amount(input, false);
        return n == null ? 0 : n.intValue();
    }

    public static double capacity(int[] quantities) {
        double n = 0;
        for (int i = 0; i < LITRES.length; i++) n += quantities[i] * LITRES[i];
        return rounded(n);
    }
    public static int plasticGrams(int[] quantities) {
        int n = 0;
        for (int i = 0; i < GRAMS.length; i++) n += quantities[i] * GRAMS[i];
        return n;
    }
}

package com.xslrdv.xintech.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class AmountFormatter {
    private static final String[] SUFFIXES = {"", "K", "M", "G", "T", "P", "E"};
    private static final DecimalFormat FORMAT = new DecimalFormat("#.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private AmountFormatter() {
    }

    public static String format(long value) {
        if (value < 0) {
            return "-" + format(-value);
        }
        if (value < 1000) {
            return String.valueOf(value);
        }

        int tier = 0;
        long divisor = 1;

        while (value / divisor >= 1000 && tier < SUFFIXES.length - 1) {
            divisor *= 1000;
            tier++;
        }

        double truncated = (double) ((value * 10) / divisor) / 10.0;

        return FORMAT.format(truncated) + SUFFIXES[tier];
    }

    public static String formatEnergy(long amount) {
        return format(amount) + " FE";
    }

    public static String formatEnergy(long amount, long capacity) {
        return format(amount) + " / " + format(capacity) + " FE";
    }

    public static String formatFluid(long amount) {
        return format(amount) + " mB";
    }

    public static String formatFluid(long amount, long capacity) {
        return format(amount) + " / " + format(capacity) + " mB";
    }

    public static String formatItems(long amount) {
        return format(amount);
    }

    public static String formatItems(long amount, long capacity) {
        return format(amount) + " / " + format(capacity);
    }
}

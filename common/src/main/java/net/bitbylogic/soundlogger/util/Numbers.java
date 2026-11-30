package net.bitbylogic.soundlogger.util;

import java.util.Locale;

public final class Numbers {

    private Numbers() {
    }

    public static String format(double value) {
        String text = String.format(Locale.ROOT, "%.2f", value);

        if (text.contains(".")) {
            text = text.replaceAll("0+$", "");
            text = text.replaceAll("\\.$", "");
        }

        if (text.equals("-0")) {
            return "0";
        }

        return text;
    }

    public static String relative(double value) {
        String text = format(value);

        if (text.equals("0")) {
            return "~";
        }

        return "~" + text;
    }

    public static float volume(float value) {
        return Math.max(0F, value);
    }

    public static float pitch(float value) {
        return Math.min(2F, Math.max(0F, value));
    }

}

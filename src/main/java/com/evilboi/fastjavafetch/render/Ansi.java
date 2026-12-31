package com.evilboi.fastjavafetch.render;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * ANSI escape code helper with color-enable toggle and visible-width calculation.
 */
public final class Ansi {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";

    public static final String RED = "\u001B[31m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BRIGHT_BLACK = "\u001B[90m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // True/256-color accents that match Ubuntu/Windows/Arch fastfetch screenshots nicely
    public static final String ORANGE = "\u001B[38;5;208m";
    public static final String ARCH_CYAN = "\u001B[38;5;39m";
    public static final String WIN_BLUE = "\u001B[38;5;33m";
    public static final String WIN10_BLUE = "\u001B[38;5;39m";
    public static final String WIN7_BLUE = "\u001B[38;5;75m";
    public static final String MINT_GREEN = "\u001B[38;5;113m";
    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;?0-9]*[a-zA-Z]");

    private final boolean enabled;

    public Ansi(final boolean enabled) {
        this.enabled = enabled;
    }

    public String wrap(final String text, final String... codes) {
        if (!enabled || text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }
        final StringBuilder sb = new StringBuilder();
        for (final String code : codes) {
            if (code != null && !code.isEmpty()) {
                sb.append(code);
            }
        }
        return sb.append(text).append(RESET).toString();
    }

    public String bold(final String text, final String color) {
        return wrap(text, BOLD, color);
    }

    public String color(final String text, final String color) {
        return wrap(text, color);
    }

    public String percentColor(final int percent) {
        if (percent >= 80) {
            return BRIGHT_RED;
        } else if (percent >= 50) {
            return BRIGHT_YELLOW;
        }
        return BRIGHT_GREEN;
    }

    public String bgBlock(final int code) {
        if (!enabled) {
            return "   ";
        }
        return "\u001B[" + code + "m   " + RESET;
    }

    public static String strip(final String input) {
        if (input == null) {
            return "";
        }
        return ANSI_PATTERN.matcher(input).replaceAll("");
    }

    public static int visibleLength(final String input) {
        return strip(input).codePointCount(0, strip(input).length());
    }
}

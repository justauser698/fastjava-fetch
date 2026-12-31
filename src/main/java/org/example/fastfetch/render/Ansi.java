package org.example.fastfetch.render;

import java.util.regex.Pattern;

/**
 * ANSI escape code helper with color-enable toggle and visible-width calculation.
 */
public final class Ansi {
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";

    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    public static final String BRIGHT_BLACK = "\u001B[90m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_MAGENTA = "\u001B[95m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // True/256-color accents that match Ubuntu/Windows/Arch fastfetch screenshots nicely
    public static final String ORANGE = "\u001B[38;5;208m";
    public static final String ARCH_CYAN = "\u001B[38;5;39m";
    public static final String WIN_BLUE = "\u001B[38;5;33m";

    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;?0-9]*[a-zA-Z]");

    private final boolean enabled;

    public Ansi(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String wrap(String text, String... codes) {
        if (!enabled || text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }
        StringBuilder sb = new StringBuilder();
        for (String code : codes) {
            if (code != null && !code.isEmpty()) {
                sb.append(code);
            }
        }
        return sb.append(text).append(RESET).toString();
    }

    public String bold(String text, String color) {
        return wrap(text, BOLD, color);
    }

    public String color(String text, String color) {
        return wrap(text, color);
    }

    public String dim(String text) {
        return wrap(text, DIM);
    }

    public String percentColor(int percent) {
        if (percent >= 80) {
            return BRIGHT_RED;
        } else if (percent >= 50) {
            return BRIGHT_YELLOW;
        }
        return BRIGHT_GREEN;
    }

    public String bgBlock(int code) {
        if (!enabled) {
            return "   ";
        }
        return "\u001B[" + code + "m   " + RESET;
    }

    public static String strip(String input) {
        if (input == null) {
            return "";
        }
        return ANSI_PATTERN.matcher(input).replaceAll("");
    }

    public static int visibleLength(String input) {
        return strip(input).codePointCount(0, strip(input).length());
    }
}

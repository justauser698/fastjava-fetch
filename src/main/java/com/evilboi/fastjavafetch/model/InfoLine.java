package com.evilboi.fastjavafetch.model;

/**
 * Represents a single labeled specification line in the output.
 * When {@code percentage} is >= 0, the renderer can optionally display
 * a color-coded percentage or mini progress bar.
 */
public record InfoLine(
        String key,
        String value,
        String group,
        int percentage,
        String suffix
) {
    public InfoLine(final String key, final String value, final String group) {
        this(key, value, group, -1, "");
    }

    public static InfoLine metered(final String key, final String value, final String group, final int percentage, final String suffix) {
        return new InfoLine(key, value, group, Math.clamp(percentage, 0, 100), suffix == null ? "" : suffix);
    }

    public boolean isMetered() {
        return percentage >= 0;
    }
}

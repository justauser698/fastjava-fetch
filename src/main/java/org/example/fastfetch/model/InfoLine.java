package org.example.fastfetch.model;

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
    public InfoLine(String key, String value, String group) {
        this(key, value, group, -1, "");
    }

    public static InfoLine metered(String key, String value, String group, int percentage, String suffix) {
        return new InfoLine(key, value, group, Math.clamp(percentage, 0, 100), suffix == null ? "" : suffix);
    }

    public boolean isMetered() {
        return percentage >= 0;
    }
}

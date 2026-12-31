package com.evilboi.fastjavafetch.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Formatting helpers and safe, time-bounded subprocess execution.
 */
public final class FormatUtil {
    private static final double KIB = 1024.0;
    private static final double MIB = KIB * 1024.0;
    private static final double GIB = MIB * 1024.0;
    private static final double TIB = GIB * 1024.0;

    private FormatUtil() {
    }

    public static String formatBytes(final long bytes) {
        if (bytes < 0) {
            return "0 B";
        }
        if (bytes >= TIB) {
            return String.format(Locale.US, "%.2f TiB", bytes / TIB);
        } else if (bytes >= GIB) {
            return String.format(Locale.US, "%.2f GiB", bytes / GIB);
        } else if (bytes >= MIB) {
            return String.format(Locale.US, "%.2f MiB", bytes / MIB);
        } else if (bytes >= KIB) {
            return String.format(Locale.US, "%.2f KiB", bytes / KIB);
        }
        return bytes + " B";
    }

    public static String formatUptime(final long uptimeSeconds) {
        if (uptimeSeconds < 0) {
            return "unknown";
        }
        final long days = uptimeSeconds / 86_400;
        final long hours = (uptimeSeconds % 86_400) / 3_600;
        final long mins = (uptimeSeconds % 3_600) / 60;

        final List<String> parts = new ArrayList<>(3);
        if (days > 0) {
            parts.add(days + (days == 1 ? " day" : " days"));
        }
        if (hours > 0) {
            parts.add(hours + (hours == 1 ? " hour" : " hours"));
        }
        if (mins > 0 || parts.isEmpty()) {
            parts.add(mins + (mins == 1 ? " min" : " mins"));
        }
        return String.join(", ", parts);
    }

    public static String formatFrequencyGHz(final long hz) {
        if (hz <= 0) {
            return "";
        }
        return String.format(Locale.US, "%.2f GHz", hz / 1_000_000_000.0);
    }

    public static int calculatePercent(final long used, final long total) {
        if (total <= 0) {
            return 0;
        }
        return (int) Math.clamp(Math.round((used * 100.0) / total), 0, 100);
    }

    /**
     * Runs a command with a short timeout and returns stdout lines, or an empty list on any error/timeout.
     */
    public static List<String> runCommand(final long timeoutMillis, final String... command) {
        Process process = null;
        try {
            final ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            process = pb.start();
            final List<String> lines = new ArrayList<>();
            try (final BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
                while (System.nanoTime() < deadline && (line = reader.readLine()) != null) {
                    lines.add(line);
                    if (lines.size() > 5000) {
                        break;
                    }
                }
            }
            if (!process.waitFor(Math.max(100, timeoutMillis / 2), TimeUnit.MILLISECONDS)) {
                process.destroyForcibly();
                return List.of();
            }
            return lines;
        } catch (final Exception ignored) {
            if (process != null) {
                process.destroyForcibly();
            }
            return List.of();
        }
    }
}

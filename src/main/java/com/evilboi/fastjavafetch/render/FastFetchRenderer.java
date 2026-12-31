package com.evilboi.fastjavafetch.render;

import com.evilboi.fastjavafetch.collector.SystemCollector.CollectedSystem;
import com.evilboi.fastjavafetch.model.InfoLine;
import com.evilboi.fastjavafetch.model.Logo;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders the OS ASCII logo side-by-side with collected system specifications.
 */
public final class FastFetchRenderer {
    public enum Style {
        CLASSIC,
        BOXED
    }

    private static final int LOGO_GAP = 4;

    private final Ansi ansi;
    private final Style style;
    private final boolean showBars;
    private final boolean showPalette;

    public FastFetchRenderer(final Ansi ansi, final Style style, final boolean showBars, final boolean showPalette) {
        this.ansi = ansi;
        this.style = style;
        this.showBars = showBars;
        this.showPalette = showPalette;
    }

    public String render(final Logo logo, final CollectedSystem system) {
        final List<String> infoLines = (style == Style.BOXED)
                ? buildBoxedLines(logo, system)
                : buildClassicLines(logo, system);

        final List<String> logoLines = (logo == null) ? List.of() : logo.lines();
        int logoWidth = 0;
        for (final String line : logoLines) {
            logoWidth = Math.max(logoWidth, Ansi.visibleLength(line));
        }

        final int totalRows = Math.max(logoLines.size(), infoLines.size());
        final StringBuilder out = new StringBuilder();
        final String gap = (logoLines.isEmpty()) ? "" : " ".repeat(LOGO_GAP);
        final String logoColor = (logo == null) ? Ansi.BRIGHT_CYAN : logo.primaryColor();

        for (int i = 0; i < totalRows; i++) {
            if (!logoLines.isEmpty()) {
                final String rawLogo = (i < logoLines.size()) ? logoLines.get(i) : "";
                final int pad = Math.max(0, logoWidth - Ansi.visibleLength(rawLogo));
                out.append(ansi.color(rawLogo, logoColor));
                if (pad > 0) {
                    out.append(" ".repeat(pad));
                }
                out.append(gap);
            }
            if (i < infoLines.size()) {
                out.append(infoLines.get(i));
            }
            out.append(System.lineSeparator());
        }
        return out.toString();
    }

    private List<String> buildClassicLines(final Logo logo, final CollectedSystem system) {
        final List<String> out = new ArrayList<>();
        final String accent = (logo == null) ? Ansi.BRIGHT_CYAN : logo.accentColor();
        final String keyColor = (logo == null) ? Ansi.BRIGHT_YELLOW : logo.accentColor();

        out.add(ansi.bold(system.title(), accent));
        out.add(ansi.color("-".repeat(system.title().length()), Ansi.BRIGHT_BLACK));

        for (final InfoLine line : system.lines()) {
            final String key = ansi.bold(line.key() + ":", keyColor);
            final String value = formatValue(line, false);
            out.add(key + " " + value);
        }

        if (showPalette) {
            out.add("");
            out.add(renderPaletteRow(40));
            out.add(renderPaletteRow(100));
        }
        return out;
    }

    private List<String> buildBoxedLines(final Logo logo, final CollectedSystem system) {
        final List<String> out = new ArrayList<>();
        final String accent = (logo == null) ? Ansi.BRIGHT_CYAN : logo.accentColor();
        final String border = Ansi.BRIGHT_BLACK;

        int maxKeyLen = 0;
        int maxValLen = 0;
        for (final InfoLine line : system.lines()) {
            maxKeyLen = Math.max(maxKeyLen, line.key().length());
            maxValLen = Math.max(maxValLen, estimatePlainValueLength(line));
        }
        final int barLen = 10;
        int innerWidth = Math.max(system.title().length(), maxKeyLen + maxValLen + 6);
        innerWidth = Math.max(42, innerWidth);

        out.add(ansi.bold(system.title(), accent));

        String previousGroup = null;
        for (final InfoLine line : system.lines()) {
            if (previousGroup == null) {
                out.add(ansi.color("┌" + "─".repeat(innerWidth) + "┐", border));
            } else if (!previousGroup.equals(line.group())) {
                out.add(ansi.color("├" + "─".repeat(innerWidth) + "┤", border));
            }
            previousGroup = line.group();

            final String paddedKey = String.format("%-" + maxKeyLen + "s", line.key());
            final String value;
            if (line.isMetered() && !line.key().startsWith("Battery")) {
                value = renderMiniBar(line.percentage(), barLen) + "  " + formatValue(line, false);
            } else {
                value = formatValue(line, false);
            }

            final String content = " " + ansi.bold(paddedKey, accent) + "  " + value;
            final int visible = Ansi.visibleLength(content);
            final int rightPad = Math.max(0, innerWidth - visible);
            out.add(ansi.color("│", border) + content + " ".repeat(rightPad) + ansi.color("│", border));
        }

        if (previousGroup != null) {
            out.add(ansi.color("└" + "─".repeat(innerWidth) + "┘", border));
        }

        if (showPalette) {
            out.add("");
            out.add(renderPaletteRow(40));
            out.add(renderPaletteRow(100));
        }
        return out;
    }

    private String formatValue(final InfoLine line, final boolean forceBar) {
        if (!line.isMetered()) {
            return ansi.color(line.value(), Ansi.BRIGHT_WHITE);
        }
        if (line.key().startsWith("Battery")) {
            final String pctColor = batteryColor(line.percentage());
            final int pctEnd = line.value().indexOf('%');
            if (pctEnd > 0) {
                return ansi.bold(line.value().substring(0, pctEnd + 1), pctColor)
                        + ansi.color(line.value().substring(pctEnd + 1), Ansi.BRIGHT_WHITE);
            }
            return ansi.color(line.value(), Ansi.BRIGHT_WHITE);
        }
        final String pctStr = "(" + line.percentage() + "%)";
        final String coloredPct = ansi.bold(pctStr, ansi.percentColor(line.percentage()));
        final String prefix = (showBars || forceBar) ? renderMiniBar(line.percentage(), 8) + " " : "";
        return prefix + ansi.color(line.value(), Ansi.BRIGHT_WHITE) + " " + coloredPct
                + ansi.color(line.suffix(), Ansi.BRIGHT_WHITE);
    }

    private int estimatePlainValueLength(final InfoLine line) {
        if (!line.isMetered()) {
            return line.value().length();
        }
        if (line.key().startsWith("Battery")) {
            return line.value().length();
        }
        return line.value().length() + 19 + line.suffix().length();
    }

    private String renderMiniBar(final int percent, final int width) {
        final int filled = Math.clamp((int) Math.round((percent / 100.0) * width), 0, width);
        final int empty = width - filled;
        final String color = ansi.percentColor(percent);
        final String filledPart = ansi.color("■".repeat(filled), color);
        final String emptyPart = ansi.color("·".repeat(empty), Ansi.BRIGHT_BLACK);
        return filledPart + emptyPart;
    }

    private String batteryColor(final int percent) {
        if (percent <= 20) {
            return Ansi.BRIGHT_RED;
        } else if (percent <= 50) {
            return Ansi.BRIGHT_YELLOW;
        }
        return Ansi.BRIGHT_GREEN;
    }

    private String renderPaletteRow(final int baseBg) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(ansi.bgBlock(baseBg + i));
        }
        return sb.toString();
    }
}

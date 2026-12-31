package org.example.fastfetch.render;

import org.example.fastfetch.collector.SystemCollector.CollectedSystem;
import org.example.fastfetch.model.InfoLine;
import org.example.fastfetch.model.Logo;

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

    public FastFetchRenderer(Ansi ansi, Style style, boolean showBars, boolean showPalette) {
        this.ansi = ansi;
        this.style = style;
        this.showBars = showBars;
        this.showPalette = showPalette;
    }

    public String render(Logo logo, CollectedSystem system) {
        List<String> infoLines = (style == Style.BOXED)
                ? buildBoxedLines(logo, system)
                : buildClassicLines(logo, system);

        List<String> logoLines = (logo == null) ? List.of() : logo.lines();
        int logoWidth = 0;
        for (String line : logoLines) {
            logoWidth = Math.max(logoWidth, Ansi.visibleLength(line));
        }

        int totalRows = Math.max(logoLines.size(), infoLines.size());
        StringBuilder out = new StringBuilder();
        String gap = (logoLines.isEmpty()) ? "" : " ".repeat(LOGO_GAP);
        String logoColor = (logo == null) ? Ansi.BRIGHT_CYAN : logo.primaryColor();

        for (int i = 0; i < totalRows; i++) {
            if (!logoLines.isEmpty()) {
                String rawLogo = (i < logoLines.size()) ? logoLines.get(i) : "";
                int pad = Math.max(0, logoWidth - Ansi.visibleLength(rawLogo));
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

    private List<String> buildClassicLines(Logo logo, CollectedSystem system) {
        List<String> out = new ArrayList<>();
        String accent = (logo == null) ? Ansi.BRIGHT_CYAN : logo.accentColor();
        String keyColor = (logo == null) ? Ansi.BRIGHT_YELLOW : logo.accentColor();

        out.add(ansi.bold(system.title(), accent));
        out.add(ansi.color("-".repeat(system.title().length()), Ansi.BRIGHT_BLACK));

        for (InfoLine line : system.lines()) {
            String key = ansi.bold(line.key() + ":", keyColor);
            String value = formatValue(line, false);
            out.add(key + " " + value);
        }

        if (showPalette) {
            out.add("");
            out.add(renderPaletteRow(40));
            out.add(renderPaletteRow(100));
        }
        return out;
    }

    private List<String> buildBoxedLines(Logo logo, CollectedSystem system) {
        List<String> out = new ArrayList<>();
        String accent = (logo == null) ? Ansi.BRIGHT_CYAN : logo.accentColor();
        String border = Ansi.BRIGHT_BLACK;

        int maxKeyLen = 0;
        int maxValLen = 0;
        for (InfoLine line : system.lines()) {
            maxKeyLen = Math.max(maxKeyLen, line.key().length());
            maxValLen = Math.max(maxValLen, estimatePlainValueLength(line));
        }
        int barLen = 10;
        int innerWidth = Math.max(system.title().length(), maxKeyLen + maxValLen + 6);
        innerWidth = Math.max(42, innerWidth);

        out.add(ansi.bold(system.title(), accent));

        String previousGroup = null;
        for (InfoLine line : system.lines()) {
            if (previousGroup == null) {
                out.add(ansi.color("┌" + "─".repeat(innerWidth) + "┐", border));
            } else if (!previousGroup.equals(line.group())) {
                out.add(ansi.color("├" + "─".repeat(innerWidth) + "┤", border));
            }
            previousGroup = line.group();

            String paddedKey = String.format("%-" + maxKeyLen + "s", line.key());
            String value;
            if (line.isMetered() && !line.key().startsWith("Battery")) {
                value = renderMiniBar(line.percentage(), barLen) + "  " + formatValue(line, false);
            } else {
                value = formatValue(line, false);
            }

            String content = " " + ansi.bold(paddedKey, accent) + "  " + value;
            int visible = Ansi.visibleLength(content);
            int rightPad = Math.max(0, innerWidth - visible);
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

    private String formatValue(InfoLine line, boolean forceBar) {
        if (!line.isMetered()) {
            return ansi.color(line.value(), Ansi.BRIGHT_WHITE);
        }
        if (line.key().startsWith("Battery")) {
            String pctColor = batteryColor(line.percentage());
            int pctEnd = line.value().indexOf('%');
            if (pctEnd > 0) {
                return ansi.bold(line.value().substring(0, pctEnd + 1), pctColor)
                        + ansi.color(line.value().substring(pctEnd + 1), Ansi.BRIGHT_WHITE);
            }
            return ansi.color(line.value(), Ansi.BRIGHT_WHITE);
        }
        String pctStr = "(" + line.percentage() + "%)";
        String coloredPct = ansi.bold(pctStr, ansi.percentColor(line.percentage()));
        String prefix = (showBars || forceBar) ? renderMiniBar(line.percentage(), 8) + " " : "";
        return prefix + ansi.color(line.value(), Ansi.BRIGHT_WHITE) + " " + coloredPct
                + ansi.color(line.suffix(), Ansi.BRIGHT_WHITE);
    }

    private int estimatePlainValueLength(InfoLine line) {
        if (!line.isMetered()) {
            return line.value().length();
        }
        if (line.key().startsWith("Battery")) {
            return line.value().length();
        }
        return line.value().length() + 19 + line.suffix().length();
    }

    private String renderMiniBar(int percent, int width) {
        int filled = (int) Math.round((percent / 100.0) * width);
        filled = Math.clamp(filled, 0, width);
        int empty = width - filled;
        String color = ansi.percentColor(percent);
        String filledPart = ansi.color("■".repeat(filled), color);
        String emptyPart = ansi.color("·".repeat(empty), Ansi.BRIGHT_BLACK);
        return filledPart + emptyPart;
    }

    private String batteryColor(int percent) {
        if (percent <= 20) {
            return Ansi.BRIGHT_RED;
        } else if (percent <= 50) {
            return Ansi.BRIGHT_YELLOW;
        }
        return Ansi.BRIGHT_GREEN;
    }

    private String renderPaletteRow(int baseBg) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(ansi.bgBlock(baseBg + i));
        }
        return sb.toString();
    }
}

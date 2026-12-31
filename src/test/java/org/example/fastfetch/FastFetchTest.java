package org.example.fastfetch;

import org.example.fastfetch.collector.SystemCollector.CollectedSystem;
import org.example.fastfetch.logo.LogoRegistry;
import org.example.fastfetch.model.InfoLine;
import org.example.fastfetch.model.Logo;
import org.example.fastfetch.render.Ansi;
import org.example.fastfetch.render.FastFetchRenderer;
import org.example.fastfetch.render.FastFetchRenderer.Style;
import org.example.fastfetch.util.FormatUtil;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FastFetchTest {

    @Test
    void formatBytesUsesBinaryUnits() {
        assertEquals("512 B", FormatUtil.formatBytes(512));
        assertEquals("1.00 KiB", FormatUtil.formatBytes(1024));
        assertEquals("1.00 MiB", FormatUtil.formatBytes(1024L * 1024L));
        assertEquals("2.50 GiB", FormatUtil.formatBytes((long) (2.5 * 1024 * 1024 * 1024)));
    }

    @Test
    void formatUptimeProducesReadableText() {
        assertEquals("0 mins", FormatUtil.formatUptime(10));
        assertEquals("1 min", FormatUtil.formatUptime(65));
        assertEquals("2 hours, 5 mins", FormatUtil.formatUptime(2 * 3600 + 5 * 60));
        assertEquals("1 day, 1 hour, 1 min", FormatUtil.formatUptime(86400 + 3600 + 60));
    }

    @Test
    void ansiVisibleLengthIgnoresEscapeCodes() {
        Ansi ansi = new Ansi(true);
        String colored = ansi.bold("Hello", Ansi.BRIGHT_CYAN);
        assertEquals(5, Ansi.visibleLength(colored));
    }

    @Test
    void logoRegistryReturnsBuiltInsAndSupportsNone() {
        assertNotNull(LogoRegistry.get("windows"));
        assertNotNull(LogoRegistry.get("arch"));
        assertNotNull(LogoRegistry.get("ubuntu"));
        assertNotNull(LogoRegistry.get("debian"));
        assertNotNull(LogoRegistry.get("fedora"));
        assertNotNull(LogoRegistry.get("linux"));
        assertNull(LogoRegistry.get("none"));
    }

    @Test
    void rendererOutputsClassicAndBoxedLayouts() {
        Logo logo = LogoRegistry.get("ubuntu");
        CollectedSystem system = new CollectedSystem("user@host", List.of(
                new InfoLine("OS", "Ubuntu 24.04 x86_64", "system"),
                InfoLine.metered("Memory", "8.00 GiB / 16.00 GiB", "hardware", 50, "")
        ));

        String classic = new FastFetchRenderer(new Ansi(false), Style.CLASSIC, false, true).render(logo, system);
        assertTrue(classic.contains("user@host"));
        assertTrue(classic.contains("OS: Ubuntu 24.04 x86_64"));
        assertTrue(classic.contains("(50%)"));

        String boxed = new FastFetchRenderer(new Ansi(false), Style.BOXED, true, false).render(logo, system);
        assertTrue(boxed.contains("┌"));
        assertTrue(boxed.contains("└"));
        assertTrue(boxed.contains("Memory"));
    }

    @Test
    void windowsLogoAvoidsAsciiSlashHyperlinksAndSpecsAreHighlighted() {
        Logo windows = LogoRegistry.get("windows");
        assertNotNull(windows);
        for (String line : windows.lines()) {
            assertTrue(!line.contains("/"), "Windows logo should not contain ASCII '/' characters");
        }

        CollectedSystem system = new CollectedSystem("user@host", List.of(
                new InfoLine("OS", "Windows 11 x86_64", "system"),
                new InfoLine("Kernel", "10.0.26300", "system")
        ));
        String rendered = new FastFetchRenderer(new Ansi(true), Style.CLASSIC, false, false).render(windows, system);
        String firstLogoLine = windows.lines().get(0);
        assertTrue(rendered.contains(Ansi.WIN_BLUE + firstLogoLine + Ansi.RESET));
        assertTrue(!rendered.contains(Ansi.BOLD + Ansi.WIN_BLUE + firstLogoLine));
        assertTrue(rendered.contains(Ansi.BOLD + Ansi.BRIGHT_CYAN + "Kernel:" + Ansi.RESET));
        assertTrue(rendered.contains(Ansi.BRIGHT_WHITE + "10.0.26300" + Ansi.RESET));
    }
}

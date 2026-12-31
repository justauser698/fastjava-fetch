package com.evilboi.fastjavafetch;

import com.evilboi.fastjavafetch.collector.SystemCollector;
import com.evilboi.fastjavafetch.logo.LogoRegistry;
import com.evilboi.fastjavafetch.model.Logo;
import com.evilboi.fastjavafetch.render.Ansi;
import com.evilboi.fastjavafetch.render.FastFetchRenderer;
import com.evilboi.fastjavafetch.render.FastFetchRenderer.Style;
import com.evilboi.fastjavafetch.util.WindowsConsole;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Entry point for fastjava-fetch: a fast, cross-platform Java terminal system info tool
 * inspired by fastfetch.
 */
public final class Main {
    private record Options(
            String logoId,
            boolean noColor,
            Style style,
            boolean showBars,
            boolean showPalette,
            boolean showHelp,
            boolean listLogos,
            boolean listAllEthernets,
            boolean listVirtualDisks,
            boolean listVirtualGpus,
            boolean listSubvolumes,
            boolean hideLocalIps,
            boolean showVer
    ) {
    }

    static void main(final String[] args) {
        final Options options = parseArgs(args);

        if (options.showHelp()) {
            printHelp();
            return;
        }

        if (options.listLogos()) {
            System.out.println("Available logos:");
            for (final Logo logo : LogoRegistry.list()) {
                System.out.printf("  %-10s %s%n", logo.id(), logo.displayName());
            }
            System.out.printf("  %-10s %s%n", "auto", "Auto-detect OS/distro (default)");
            System.out.printf("  %-10s %s%n", "none", "Hide logo");
            return;
        }

        WindowsConsole.enableAnsiAndUtf8();
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        } catch (final Throwable ignored) {
        }

        final boolean useColor = !options.noColor() && System.getenv("NO_COLOR") == null;
        final Ansi ansi = new Ansi(useColor);

        final Logo logo = LogoRegistry.get(options.logoId());
        final SystemCollector.CollectedSystem system = new SystemCollector().collect(
                options.listAllEthernets(),
                options.listVirtualDisks(),
                options.listVirtualGpus(),
                options.listSubvolumes(),
                options.hideLocalIps,
                options.showVer
        );
        final FastFetchRenderer renderer = new FastFetchRenderer(
                ansi,
                options.style(),
                options.showBars(),
                options.showPalette()
        );

        System.out.print(renderer.render(logo, system));
    }

    private static Options parseArgs(final String[] args) {
        String logoId = "auto";
        boolean noColor = false;
        Style style = loadDefaultStyle();
        boolean showBars = false;
        boolean showPalette = true;
        boolean showHelp = false;
        boolean listLogos = false;
        boolean listAllEthernets = false;
        boolean listVirtualDisks = false;
        boolean listVirtualGpus = false;
        boolean listSubvolumes = false;
        boolean hideLocalIps = false;
        boolean showVer = false;

        for (int i = 0; i < args.length; i++) {
            final String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> showHelp = true;
                case "--list-logos" -> listLogos = true;
                case "--no-color" -> noColor = true;
                case "--no-palette" -> showPalette = false;
                case "--list-all-ethernets" -> listAllEthernets = true;
                case "--list-virtual-disks" -> listVirtualDisks = true;
                case "--list-virtual-gpus" -> listVirtualGpus = true;
                case "--list-subvolumes" -> listSubvolumes = true;
                case "--show-version" -> showVer = true;
                case "--bars" -> showBars = true;
                case "--boxed" -> style = Style.BOXED;
                case "--classic" -> style = Style.CLASSIC;
                case "--hide-local-ips" -> hideLocalIps = true;
                case "-l", "--logo" -> {
                    if (i + 1 < args.length) {
                        logoId = args[++i];
                    }
                }
                case "-s", "--style" -> {
                    if (i + 1 < args.length) {
                        final String val = args[++i].toLowerCase();
                        style = val.equals("boxed") ? Style.BOXED : Style.CLASSIC;
                    }
                }
                default -> {
                    if (arg.startsWith("--logo=")) {
                        logoId = arg.substring("--logo=".length());
                    } else if (arg.startsWith("--style=")) {
                        final String val = arg.substring("--style=".length()).toLowerCase();
                        style = val.equals("boxed") ? Style.BOXED : Style.CLASSIC;
                    }
                }
            }
        }

        return new Options(logoId, noColor, style, showBars, showPalette, showHelp, listLogos, listAllEthernets, listVirtualDisks, listVirtualGpus, listSubvolumes, hideLocalIps, showVer);
    }

    private static Style loadDefaultStyle() {
        try (final InputStream in = Main.class.getResourceAsStream("/fastfetch.properties")) {
            if (in != null) {
                final Properties props = new Properties();
                props.load(in);
                in.close();
                final String val = props.getProperty("default.style", "classic").trim().toLowerCase();
                if (val.equals("boxed")) {
                    return Style.BOXED;
                }
            }
        } catch (final IOException ignored) {
        }
        return Style.CLASSIC;
    }

    private static void printHelp() {
        IO.println("""
                fastjava-fetch - Cross-platform system info viewer (Windows & Linux)

                Usage:
                  java -jar fastjava-fetch.jar [options]

                Options:
                  -l, --logo <name>       Select logo: auto, windows, windows10, windows7, arch, ubuntu, mint, debian, fedora, linux, none
                  -s, --style <style>     Output style: classic (default), boxed
                  --boxed                 Shortcut for --style boxed
                  --classic               Shortcut for --style classic
                  --bars                  Show mini usage bars for memory, swap, and disks
                  --no-color              Disable ANSI colors
                  --no-palette            Hide the 16-color palette blocks at the bottom
                  --list-logos            List all built-in ASCII logos
                  --list-all-ethernets    Show all network interfaces including virtual adapters
                  --list-virtual-disks    Show virtual and container disks (hidden by default)
                  --list-virtual-gpus     Show virtual and software GPUs (hidden by default)
                  --list-subvolumes       Show duplicate filesystem subvolumes (hidden by default)
                  --hide-local-ips        Hides local IPs, good for all the paranoid people out there (me included)
                  -h, --help              Show this help message
                """);
    }
}

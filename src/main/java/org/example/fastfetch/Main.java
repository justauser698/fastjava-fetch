package org.example.fastfetch;

import org.example.fastfetch.collector.SystemCollector;
import org.example.fastfetch.logo.LogoRegistry;
import org.example.fastfetch.model.Logo;
import org.example.fastfetch.render.Ansi;
import org.example.fastfetch.render.FastFetchRenderer;
import org.example.fastfetch.render.FastFetchRenderer.Style;
import org.example.fastfetch.util.WindowsConsole;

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
            boolean listLogos
    ) {
    }

    public static void main(String[] args) {
        Options options = parseArgs(args);

        if (options.showHelp()) {
            printHelp();
            return;
        }

        if (options.listLogos()) {
            System.out.println("Available logos:");
            for (Logo logo : LogoRegistry.list()) {
                System.out.printf("  %-10s %s%n", logo.id(), logo.displayName());
            }
            System.out.printf("  %-10s %s%n", "auto", "Auto-detect OS/distro (default)");
            System.out.printf("  %-10s %s%n", "none", "Hide logo");
            return;
        }

        WindowsConsole.enableAnsiAndUtf8();
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
        }

        boolean useColor = !options.noColor() && System.getenv("NO_COLOR") == null;
        Ansi ansi = new Ansi(useColor);

        Logo logo = LogoRegistry.get(options.logoId());
        SystemCollector.CollectedSystem system = new SystemCollector().collect();
        FastFetchRenderer renderer = new FastFetchRenderer(
                ansi,
                options.style(),
                options.showBars(),
                options.showPalette()
        );

        System.out.print(renderer.render(logo, system));
    }

    private static Options parseArgs(String[] args) {
        String logoId = "auto";
        boolean noColor = false;
        Style style = loadDefaultStyle();
        boolean showBars = false;
        boolean showPalette = true;
        boolean showHelp = false;
        boolean listLogos = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> showHelp = true;
                case "--list-logos" -> listLogos = true;
                case "--no-color" -> noColor = true;
                case "--no-palette" -> showPalette = false;
                case "--bars" -> showBars = true;
                case "--boxed" -> style = Style.BOXED;
                case "--classic" -> style = Style.CLASSIC;
                case "-l", "--logo" -> {
                    if (i + 1 < args.length) {
                        logoId = args[++i];
                    }
                }
                case "-s", "--style" -> {
                    if (i + 1 < args.length) {
                        String val = args[++i].toLowerCase();
                        style = val.equals("boxed") ? Style.BOXED : Style.CLASSIC;
                    }
                }
                default -> {
                    if (arg.startsWith("--logo=")) {
                        logoId = arg.substring("--logo=".length());
                    } else if (arg.startsWith("--style=")) {
                        String val = arg.substring("--style=".length()).toLowerCase();
                        style = val.equals("boxed") ? Style.BOXED : Style.CLASSIC;
                    }
                }
            }
        }

        return new Options(logoId, noColor, style, showBars, showPalette, showHelp, listLogos);
    }

    private static Style loadDefaultStyle() {
        try (InputStream in = Main.class.getResourceAsStream("/fastfetch.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String val = props.getProperty("default.style", "classic").trim().toLowerCase();
                if (val.equals("boxed")) {
                    return Style.BOXED;
                }
            }
        } catch (IOException ignored) {
        }
        return Style.CLASSIC;
    }

    private static void printHelp() {
        System.out.println("""
                fastjava-fetch - Cross-platform system info viewer (Windows & Linux)

                Usage:
                  java -jar fastjava-fetch.jar [options]

                Options:
                  -l, --logo <name>       Select logo: auto, windows, arch, ubuntu, debian, fedora, linux, none
                  -s, --style <style>     Output style: classic (default), boxed
                  --boxed                 Shortcut for --style boxed
                  --classic               Shortcut for --style classic
                  --bars                  Show mini usage bars for memory, swap, and disks
                  --no-color              Disable ANSI colors
                  --no-palette            Hide the 16-color palette blocks at the bottom
                  --list-logos            List all built-in ASCII logos
                  -h, --help              Show this help message
                """);
    }
}

package org.example.fastfetch.logo;

import org.example.fastfetch.model.Logo;
import org.example.fastfetch.render.Ansi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Built-in ASCII logos inspired by fastfetch for Windows and popular Linux distributions.
 */
public final class LogoRegistry {
    private static final Map<String, Logo> LOGOS = new LinkedHashMap<>();

    static {
        register(new Logo(
                "windows",
                "Windows 11/10",
                Ansi.WIN_BLUE,
                Ansi.BRIGHT_BLUE,
                Ansi.BRIGHT_CYAN,
                List.of(
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "                                    ",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱",
                        "╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱  ╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱╱"
                )
        ));

        register(new Logo(
                "arch",
                "Arch Linux",
                Ansi.ARCH_CYAN,
                Ansi.BRIGHT_CYAN,
                Ansi.ARCH_CYAN,
                List.of(
                        "                  -`                  ",
                        "                 .o+`                 ",
                        "                `ooo/                 ",
                        "               `+oooo:                ",
                        "              `+oooooo:               ",
                        "              -+oooooo+:              ",
                        "            `/:-:++oooo+:             ",
                        "           `/++++/+++++++:            ",
                        "          `/++++++++++++++:           ",
                        "         `/+++ooooooooooooo/`         ",
                        "        ./ooosssso++osssssso+`        ",
                        "       .oossssso-````/ossssss+`       ",
                        "      -osssssso.      :ssssssso.      ",
                        "     :osssssss/        osssso+++.     ",
                        "    /ossssssss/        +ssssooo/-     ",
                        "  `/ossssso+/:-        -:/+osssso+-   ",
                        " `+sso+:-`                 `.-/+oso:  ",
                        "`++:.                           `-/+/",
                        ".`                                 `/"
                )
        ));

        register(new Logo(
                "ubuntu",
                "Ubuntu",
                Ansi.ORANGE,
                Ansi.BRIGHT_RED,
                Ansi.ORANGE,
                List.of(
                        "                             ....   ",
                        "              .',:clooo:  .:looooo;.",
                        "           .;looooooooc  .oooooooooo'",
                        "        .;looooool:,''.  :ooooooooooc",
                        "       ;looool;.         'oooooooooo,",
                        "      ;clool'             .cooooooc.  ,,",
                        "         ...                ......  .:oo,",
                        "  .;clol:,.                        .loooo'",
                        " :ooooooooo,                        'ooool",
                        "'ooooooooooo.                        loooo.",
                        "'ooooooooool                         coooo.",
                        " ,loooooooc.                        .loooo.",
                        "   .,;;;'.                          ;ooooc",
                        "       ...                         ,ooool.",
                        "    .cooooc.              ..',,'.  .cooo.",
                        "      ;ooooo:.           ;oooooooc.  :l.",
                        "       .coooooc,..      coooooooooo.",
                        "         .:ooooooolc:. .ooooooooooo'",
                        "           .':loooooo;  ,oooooooooc",
                        "               ..';::c'  .;loooo:'"
                )
        ));

        register(new Logo(
                "debian",
                "Debian",
                Ansi.BRIGHT_RED,
                Ansi.RED,
                Ansi.BRIGHT_RED,
                List.of(
                        "       _,met$$$$$gg.          ",
                        "    ,g$$$$$$$$$$$$$$$P.       ",
                        "  ,g$$P\"     \"\"\"Y$$.\".        ",
                        " ,$$P'              `$$$.     ",
                        "',$$P       ,ggs.     `$$b:   ",
                        "`d$$'     ,$P\"'   .    $$$    ",
                        " $$P      d$'     ,    $$P    ",
                        " $$:      $$.   -    ,d$$'    ",
                        " $$;      Y$b._   _,d$P'      ",
                        " Y$$.    `.`\"Y$$$$P\"'         ",
                        " `$$b      \"-.__              ",
                        "  `Y$$                        ",
                        "   `Y$$.                      ",
                        "     `$$b.                    ",
                        "       `Y$$b.                 ",
                        "          `\"Y$b._             ",
                        "              `\"\"\"\"           "
                )
        ));

        register(new Logo(
                "fedora",
                "Fedora",
                Ansi.BRIGHT_BLUE,
                Ansi.CYAN,
                Ansi.BRIGHT_BLUE,
                List.of(
                        "             .',;::::;,'.         ",
                        "         .';:cccccccccccc:;,.     ",
                        "      .;cccccccccccccccccccccc;.  ",
                        "    .:cccccccccccccccccccccccccc:.",
                        "  .;ccccccccccccc;.:dddl:.;ccccccc;.",
                        " .:ccccccccccccc;OWMKOOXMWd;ccccccc:.",
                        ".:ccccccccccccc;KMMc;cc;xMMc;ccccccc:.",
                        ",cccccccccccccc;MMM.;cc;;WW:;cccccccc,",
                        ":cccccccccccccc;MMM.;cccccccccccccccc:",
                        ":ccccccc;oxOOOo;MMM0OOk.;cccccccccccc:",
                        "cccccc;0MMKxdd:;MMMkddc.;cccccccccccc;",
                        "ccccc;XM0';cccc;MMM.;cccccccccccccccc'",
                        "ccccc;MMo;ccccc;MMW.;ccccccccccccccc;",
                        "ccccc;0MNc.ccc.xMMd;ccccccccccccccc;",
                        "cccccc;dNMWXXXWM0:;cccccccccccccc:,",
                        "cccccccc;.:odl:.;cccccccccccccc:,.",
                        ":cccccccccccccccccccccccccccc:'.  ",
                        ".:cccccccccccccccccccccc:;,..     ",
                        "  '::cccccccccccccc::;,.          "
                )
        ));

        register(new Logo(
                "linux",
                "Linux (Generic)",
                Ansi.BRIGHT_YELLOW,
                Ansi.WHITE,
                Ansi.BRIGHT_YELLOW,
                List.of(
                        "        #####        ",
                        "       #######       ",
                        "       ##O#O##       ",
                        "       #######       ",
                        "     ###########     ",
                        "    #############    ",
                        "   ###############   ",
                        "   ################  ",
                        "  #################  ",
                        "#####################",
                        "#####################",
                        "  #################  "
                )
        ));
    }

    private LogoRegistry() {
    }

    private static void register(Logo logo) {
        LOGOS.put(logo.id(), logo);
    }

    public static List<Logo> list() {
        return List.copyOf(LOGOS.values());
    }

    public static Logo get(String requestedId) {
        if (requestedId == null || requestedId.isBlank() || requestedId.equalsIgnoreCase("auto")) {
            return detectLogo();
        }
        String key = requestedId.toLowerCase(Locale.ROOT).trim();
        if (key.equals("none")) {
            return null;
        }
        return LOGOS.getOrDefault(key, detectLogo());
    }

    public static Logo detectLogo() {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (osName.contains("win")) {
            return LOGOS.get("windows");
        }
        if (osName.contains("linux")) {
            Map<String, String> osRelease = readOsRelease();
            String combined = (osRelease.getOrDefault("ID", "") + " "
                    + osRelease.getOrDefault("ID_LIKE", "") + " "
                    + osRelease.getOrDefault("PRETTY_NAME", "")).toLowerCase(Locale.ROOT);
            if (combined.contains("arch") || combined.contains("manjaro") || combined.contains("endeavour")) {
                return LOGOS.get("arch");
            }
            if (combined.contains("ubuntu") || combined.contains("mint") || combined.contains("pop")) {
                return LOGOS.get("ubuntu");
            }
            if (combined.contains("debian")) {
                return LOGOS.get("debian");
            }
            if (combined.contains("fedora") || combined.contains("rhel") || combined.contains("centos")) {
                return LOGOS.get("fedora");
            }
        }
        return LOGOS.get("linux");
    }

    public static Map<String, String> readOsRelease() {
        Map<String, String> map = new LinkedHashMap<>();
        Path path = Path.of("/etc/os-release");
        if (!Files.isReadable(path)) {
            return map;
        }
        try {
            for (String line : Files.readAllLines(path)) {
                int idx = line.indexOf('=');
                if (idx <= 0 || line.startsWith("#")) {
                    continue;
                }
                String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if (v.length() >= 2 && v.startsWith("\"") && v.endsWith("\"")) {
                    v = v.substring(1, v.length() - 1);
                }
                map.put(k, v);
            }
        } catch (IOException ignored) {
        }
        return map;
    }
}

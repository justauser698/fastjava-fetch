package com.evilboi.fastjavafetch.logo;

import com.evilboi.fastjavafetch.model.Logo;
import com.evilboi.fastjavafetch.render.Ansi;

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
                "Windows 11",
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
                "windows10",
                "Windows 10",
                Ansi.WIN10_BLUE,
                Ansi.BRIGHT_CYAN,
                Ansi.BRIGHT_CYAN,
                List.of(
                        "                                ..,",
                        "                    ....,,:;+ccllll",
                        "      ...,,+:;  cllllllllllllllllll",
                        ",cclllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "                                   ",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "llllllllllllll  lllllllllllllllllll",
                        "`'ccllllllllll  lllllllllllllllllll",
                        "      ```''*:;  :ccllllllllllllllll",
                        "                    ````''*::ccllll",
                        "                                ``'"
                )
        ));

        register(new Logo(
                "windows7",
                "Windows 7",
                Ansi.WIN7_BLUE,
                Ansi.BRIGHT_CYAN,
                Ansi.WIN7_BLUE,
                List.of(
                        "        ,.=:!!t3Z3z.,                 ",
                        "       :tt:::tt333EE3                 ",
                        "       Et:::ztt33EEEL @Ee.,      ..,  ",
                        "      ;tt:::tt333EE7 ;EEEEEEttttt33#  ",
                        "     :Et:::zt333EEQ. $EEEEEttttt33QL  ",
                        "     it::::tt333EEF @EEEEEEttttt33F   ",
                        "    ;3=*^```\"*4EEV :EEEEEEttttt33@.   ",
                        "    ,.=::::!t=., ` @EEEEEEtttz33QF    ",
                        "   ;::::::::zt33)   \"4EEEtttji3P*     ",
                        "  :t::::::::tt33.:Z3z..  `` ,..g.     ",
                        "  i::::::::zt33F AEEEtttt::::ztF      ",
                        " ;:::::::::t33V ;EEEttttt::::t3       ",
                        " E::::::::zt33L @EEEtttt::::z3F       ",
                        "{3=*^```\"*4E3) ;EEEtttt:::::tZ`       ",
                        "             ` :EEEEtttt::::z7        ",
                        "                 \"VEzjt:;;z>*`        "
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
                "mint",
                "Linux Mint",
                Ansi.MINT_GREEN,
                Ansi.BRIGHT_GREEN,
                Ansi.MINT_GREEN,
                List.of(
                        "             ...-::::::-...             ",
                        "          .-MMMMMMMMMMMMMMMM-.          ",
                        "      .-MMMM`..-::::::::-..`MMMM-.      ",
                        "    .:MMMM.:MMMMMMMMMMMMMMMM:.MMMM:.    ",
                        "  .-MMM-MM--MMMMMMMMMMMMMMMM--MM-MMM-.  ",
                        " `:MMM:MM`  :MM:..----::----..:MM:MMM:` ",
                        " :MMM:MMM`  :MM:`     ..     `:MMM:MMM: ",
                        ".MMM.MMMM`  :MM.  -MM.  .MM-  `MMMM.MMM.",
                        ":MMM:MMMM`  :MM.  -MM-  -MM-  `MMMM:MMM:",
                        ":MMM:MMMM`  :MM.  -MM-  -MM-  `MMMM:MMM:",
                        ":MMM:MMMM`  :MM.  -MM-  -MM-  `MMMM:MMM:",
                        ".MMM.MMMM`  :MM.  -MM-  -MM-  `MMMM.MMM.",
                        " :MMM:MMM`  :MM:..:MM:..:MM:..:MMM:MMM: ",
                        " `:MMM:MM`                    :MM:MMM:` ",
                        "  .-MMM-MM--..::::::::::::..--MM-MMM-.  ",
                        "    .:MMMM.:MMMMMMMMMMMMMMMM:.MMMM:.    ",
                        "      .-MMMM`..-::::::::-..`MMMM-.      ",
                        "          .-MMMMMMMMMMMMMMMM-.          ",
                        "             ...-::::::-...             "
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

    private static void register(final Logo logo) {
        LOGOS.put(logo.id(), logo);
    }

    public static List<Logo> list() {
        return List.copyOf(LOGOS.values());
    }

    public static Logo get(final String requestedId) {
        if (requestedId == null || requestedId.isBlank() || requestedId.equalsIgnoreCase("auto")) {
            return detectLogo();
        }
        String key = requestedId.toLowerCase(Locale.ROOT).trim();
        if (key.equals("none")) {
            return null;
        }
        key = switch (key) {
            case "win10", "windows-10", "windows_10", "windows 10" -> "windows10";
            case "win7", "windows-7", "windows_7", "windows 7" -> "windows7";
            case "win11", "windows11", "windows-11", "windows_11", "windows 11" -> "windows";
            case "linuxmint", "linux-mint", "linux_mint", "linux mint", "lmde" -> "mint";
            default -> key;
        };
        return LOGOS.getOrDefault(key, detectLogo());
    }

    public static Logo detectWindowsLogo(final String osName) {
        final String lower = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        if (lower.contains("windows 11") || lower.contains("win11")) {
            return LOGOS.get("windows");
        }
        if (lower.contains("windows 10") || lower.contains("windows 8") || lower.contains("win10")) {
            return LOGOS.get("windows10");
        }
        if (lower.contains("windows 7") || lower.contains("win7")
                || lower.contains("windows vista") || lower.contains("windows xp")) {
            return LOGOS.get("windows7");
        }
        return LOGOS.get("windows");
    }

    public static Logo detectLogo() {
        final String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (osName.contains("win")) {
            return detectWindowsLogo(osName);
        }
        if (osName.contains("linux")) {
            return detectLinuxLogo(readOsRelease());
        }
        return LOGOS.get("linux");
    }

    public static Logo detectLinuxLogo(final Map<String, String> osRelease) {
        final Map<String, String> safe = osRelease == null ? Map.of() : osRelease;
        final String combined = (safe.getOrDefault("ID", "") + " "
                + safe.getOrDefault("ID_LIKE", "") + " "
                + safe.getOrDefault("PRETTY_NAME", "")).toLowerCase(Locale.ROOT);
        if (combined.contains("mint") || combined.contains("lmde")) {
            return LOGOS.get("mint");
        }
        if (combined.contains("arch") || combined.contains("manjaro") || combined.contains("endeavour")) {
            return LOGOS.get("arch");
        }
        if (combined.contains("ubuntu") || combined.contains("pop")) {
            return LOGOS.get("ubuntu");
        }
        if (combined.contains("debian")) {
            return LOGOS.get("debian");
        }
        if (combined.contains("fedora") || combined.contains("rhel") || combined.contains("centos")) {
            return LOGOS.get("fedora");
        }
        return LOGOS.get("linux");
    }

    public static Map<String, String> readOsRelease() {
        final Map<String, String> map = new LinkedHashMap<>();
        final Path path = Path.of("/etc/os-release");
        if (!Files.isReadable(path)) {
            return map;
        }
        try {
            for (final String line : Files.readAllLines(path)) {
                final int idx = line.indexOf('=');
                if (idx <= 0 || line.startsWith("#")) {
                    continue;
                }
                final String k = line.substring(0, idx).trim();
                String v = line.substring(idx + 1).trim();
                if (v.length() >= 2 && v.startsWith("\"") && v.endsWith("\"")) {
                    v = v.substring(1, v.length() - 1);
                }
                map.put(k, v);
            }
        } catch (final IOException ignored) {
        }
        return map;
    }
}

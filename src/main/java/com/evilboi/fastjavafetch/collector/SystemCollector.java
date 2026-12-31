package com.evilboi.fastjavafetch.collector;

import com.evilboi.fastjavafetch.logo.LogoRegistry;
import com.evilboi.fastjavafetch.model.InfoLine;
import com.evilboi.fastjavafetch.util.FormatUtil;
import com.evilboi.fastjavafetch.util.WindowsConsole;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.COM.WbemcliUtil.WmiResult;
import com.sun.jna.platform.win32.WinReg;
import de.kizzyjune.DataProvider;
import de.kizzyjune.DetectVm;
import oshi.SystemInfo;
import oshi.driver.windows.wmi.Win32VideoController;
import oshi.driver.windows.wmi.Win32VideoController.VideoControllerProperty;
import oshi.hardware.CentralProcessor;
import oshi.hardware.Display;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HWPartition;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.hardware.PowerSource;
import oshi.hardware.VirtualMemory;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;
import oshi.util.platform.windows.WmiUtil;

import java.awt.DisplayMode;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Collects cross-platform hardware and OS specifications for Windows and Linux using OSHI
 * plus fast, safe environment and filesystem probes.
 */
public final class SystemCollector {
    private static final Map<String, String> MONITOR_MANUFACTURERS = Map.ofEntries(
            Map.entry("AAC", "Acer"),
            Map.entry("ACR", "Acer"),
            Map.entry("ACI", "ASUS"),
            Map.entry("ASU", "ASUS"),
            Map.entry("AUS", "ASUS"),
            Map.entry("AOC", "AOC"),
            Map.entry("APP", "Apple"),
            Map.entry("AUO", "AU Optronics"),
            Map.entry("BNQ", "BenQ"),
            Map.entry("BOE", "BOE"),
            Map.entry("CMN", "Innolux"),
            Map.entry("CMO", "Innolux"),
            Map.entry("DEL", "Dell"),
            Map.entry("ENC", "EIZO"),
            Map.entry("GBT", "Gigabyte"),
            Map.entry("GSM", "LG"),
            Map.entry("HKC", "HKC"),
            Map.entry("HPN", "HP"),
            Map.entry("HWP", "HP"),
            Map.entry("IVM", "iiyama"),
            Map.entry("KTC", "KTC"),
            Map.entry("LEN", "Lenovo"),
            Map.entry("LGD", "LG Display"),
            Map.entry("MSI", "MSI"),
            Map.entry("NEC", "NEC"),
            Map.entry("PHL", "Philips"),
            Map.entry("SAM", "Samsung"),
            Map.entry("SDC", "Samsung Display"),
            Map.entry("SHP", "Sharp"),
            Map.entry("SNY", "Sony"),
            Map.entry("VSC", "ViewSonic")
    );

    public record CollectedSystem(
            String title,
            List<InfoLine> lines
    ) {
    }

    public CollectedSystem collect(
            final boolean listAllEthernets,
            final boolean listVirtualDisks,
            final boolean listVirtualGpus,
            final boolean listSubvolumes,
            final boolean hideLocalIps,
            final boolean showVer
    ) {
        final SystemInfo si = new SystemInfo();
        final OperatingSystem os = si.getOperatingSystem();
        final HardwareAbstractionLayer hal = si.getHardware();

        final String user = detectUser();
        final String host = detectHost(os);
        final String title = user + "@" + host;

        final List<InfoLine> lines = new ArrayList<>();

        // --- OS / System group ---
        if (showVer) lines.add(new InfoLine("FastJava-Fetch version", DataProvider.VERSION,"fastjava-fetch"));
        lines.add(new InfoLine("OS", formatOs(os), "system"));
        final String hostModel = formatHostModel(hal);
        if (!hostModel.isBlank()) {
            lines.add(new InfoLine("Host", hostModel, "system"));
        }
        lines.add(new InfoLine("Kernel", formatKernel(os), "system"));
        lines.add(new InfoLine("Uptime", FormatUtil.formatUptime(os.getSystemUptime()), "system"));

        final String packages = detectPackages();
        if (!packages.isBlank()) {
            lines.add(new InfoLine("Packages", packages, "system"));
        }

        final String shell = detectShell(os);
        if (!shell.isBlank()) {
            lines.add(new InfoLine("Shell", shell, "system"));
        }

        addDisplays(lines, hal);

        final String de = detectDe();
        if (!de.isBlank()) {
            lines.add(new InfoLine("DE", de, "system"));
        }
        final String wm = detectWm();
        if (!wm.isBlank()) {
            lines.add(new InfoLine("WM", wm, "system"));
        }
        final String terminal = detectTerminal(os);
        if (!terminal.isBlank()) {
            lines.add(new InfoLine("Terminal", terminal, "system"));
        }

        // --- Hardware group ---
        lines.add(new InfoLine("CPU", formatCpu(hal.getProcessor()), "hardware"));

        addGpus(lines, hal, listVirtualGpus);

        final GlobalMemory mem = hal.getMemory();
        final long memTotal = mem.getTotal();
        final long memUsed = memTotal - mem.getAvailable();
        final int memPct = FormatUtil.calculatePercent(memUsed, memTotal);
        lines.add(InfoLine.metered(
                "Memory",
                FormatUtil.formatBytes(memUsed) + " / " + FormatUtil.formatBytes(memTotal),
                "hardware",
                memPct,
                ""
        ));

        final VirtualMemory vm = mem.getVirtualMemory();
        final long swapTotal = vm.getSwapTotal();
        if (swapTotal > 0) {
            final long swapUsed = vm.getSwapUsed();
            final int swapPct = FormatUtil.calculatePercent(swapUsed, swapTotal);
            lines.add(InfoLine.metered(
                    "Swap",
                    FormatUtil.formatBytes(swapUsed) + " / " + FormatUtil.formatBytes(swapTotal),
                    "hardware",
                    swapPct,
                    ""
            ));
        }

        lines.add(new InfoLine("Processes", String.valueOf(os.getProcessCount()), "hardware"));

        // --- Storage group ---
        addDisks(lines, os.getFileSystem(), hal, listVirtualDisks, listSubvolumes);

        // --- Extra / Network group ---
        addBattery(lines, hal);
        addLocalIps(lines, hal, listAllEthernets, hideLocalIps);

        final String locale = Locale.getDefault().toLanguageTag();
        if (!locale.isBlank()) {
            lines.add(new InfoLine("Locale", locale, "extra"));
        }

        lines.add(new InfoLine("Is virtual machine", DetectVm.isVm() ? "Yes" : "No", "extra"));

        if (os.getFamily().toLowerCase(Locale.ROOT).contains("windows")) {
            lines.add(new InfoLine("Is Windows PE", Advapi32Util.registryKeyExists(WinReg.HKEY_LOCAL_MACHINE, "SYSTEM\\CurrentControlSet\\Control\\MiniNT") ? "Yes" : "No", "extra"));
        }

        return new CollectedSystem(title, lines);
    }

    private String detectUser() {
        String user = System.getProperty("user.name");
        if (user == null || user.isBlank()) {
            user = System.getenv("USER");
        }
        if (user == null || user.isBlank()) {
            user = System.getenv("USERNAME");
        }
        return (user == null || user.isBlank()) ? "user" : user;
    }

    private String detectHost(final OperatingSystem os) {
        try {
            final String host = os.getNetworkParams().getHostName();
            if (host != null && !host.isBlank()) {
                return host;
            }
        } catch (final Throwable ignored) {
            // I definitely need to add a crash handler
            // Best way would be a console one
        }
        final String envHost = System.getenv("COMPUTERNAME");
        if (envHost != null && !envHost.isBlank()) {
            return envHost;
        }
        return "localhost";
    }

    private String formatOs(final OperatingSystem os) {
        final String arch = normalizeArch(System.getProperty("os.arch", ""));
        if (!WindowsConsole.isWindows()) {
            final Map<String, String> osRelease = LogoRegistry.readOsRelease();
            final String pretty = osRelease.get("PRETTY_NAME");
            if (pretty != null && !pretty.isBlank()) {
                return pretty + (arch.isBlank() ? "" : " " + arch);
            }
        }
        final String family = os.getFamily();
        final OperatingSystem.OSVersionInfo ver = os.getVersionInfo();
        final StringBuilder sb = new StringBuilder();
        sb.append(family);
        if (ver.getVersion() != null && !ver.getVersion().isBlank()) {
            sb.append(' ').append(ver.getVersion());
        }
        if (ver.getCodeName() != null && !ver.getCodeName().isBlank()) {
            sb.append(" (").append(ver.getCodeName()).append(')');
        }
        if (!arch.isBlank()) {
            sb.append(' ').append(arch);
        }
        return sb.toString().trim();
    }

    private String normalizeArch(final String raw) {
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "amd64", "x86_64" -> "x86_64";
            case "aarch64", "arm64" -> "aarch64";
            case "x86", "i386", "i686" -> "x86";
            default -> raw;
        };
    }

    public static String combineHostManufacturerAndModel(final String manufacturer, final String model) {
        final String cleanMfg = cleanSystemString(manufacturer);
        final String cleanModel = cleanSystemString(model);
        if (cleanModel.isBlank()) {
            return cleanMfg;
        }
        if (cleanMfg.isBlank() || cleanModel.toLowerCase(Locale.ROOT).startsWith(cleanMfg.toLowerCase(Locale.ROOT))) {
            return cleanModel;
        }
        return cleanMfg + " " + cleanModel;
    }

    public static String formatHostModel(final HardwareAbstractionLayer hal) {
        String mfg = "";
        String model = "";
        try {
            mfg = cleanSystemString(hal.getComputerSystem().getManufacturer());
            model = cleanSystemString(hal.getComputerSystem().getModel());
        } catch (final Throwable ignored) {
        }
        if (WindowsConsole.isWindows()) {
            final String biosKey = "HARDWARE\\DESCRIPTION\\System\\BIOS";
            if (mfg.isBlank()) {
                mfg = cleanSystemString(WindowsConsole.readHklmString(biosKey, "SystemManufacturer"));
                if (mfg.isBlank()) {
                    mfg = cleanSystemString(WindowsConsole.readHklmString(biosKey, "BaseBoardManufacturer"));
                }
            }
            if (model.isBlank()) {
                model = cleanSystemString(WindowsConsole.readHklmString(biosKey, "SystemProductName"));
                if (model.isBlank()) {
                    model = cleanSystemString(WindowsConsole.readHklmString(biosKey, "BaseBoardProduct"));
                }
            }
        }
        return combineHostManufacturerAndModel(mfg, model);
    }

    private static String cleanSystemString(final String value) {
        if (value == null) {
            return "";
        }
        final String trimmed = value.trim();
        final String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.isEmpty() || lower.equals("unknown") || lower.equals("none")
                || lower.equals("default string") || lower.contains("to be filled by o.e.m.")
                || lower.equals("system product name") || lower.equals("system manufacturer")) {
            return "";
        }
        return trimmed;
    }

    private String formatKernel(final OperatingSystem os) {
        final String build = os.getVersionInfo().getBuildNumber();
        if (WindowsConsole.isWindows()) {
            final String ver = "NT " + System.getProperty("os.version", "");
            // I don't think this will run on any MS-DOS-based Windows versions, so I'll just add NT
            if (build != null && !build.isBlank()) {
                return ver.isBlank() ? build : ver + "." + build;
            }
            return ver;
        }
        final String osName = System.getProperty("os.name", "Linux");
        final String osVer = System.getProperty("os.version", "");
        return (osName + " " + osVer).trim();
    }

    private String detectPackages() {
        final List<String> parts = new ArrayList<>();
        if (WindowsConsole.isWindows()) {
            final long choco = countChildDirs(Path.of("C:\\ProgramData\\chocolatey\\lib"));
            if (choco > 0) {
                parts.add(choco + " (choco)");
            }
            final String userHome = System.getProperty("user.home", "");
            if (!userHome.isBlank()) {
                final long scoop = countChildDirs(Path.of(userHome, "scoop", "apps"));
                if (scoop > 0) {
                    parts.add(scoop + " (scoop)");
                }
            }
        } else {
            // Fast file-based checks for Linux package managers (no slow subprocesses)
            final long pacman = countChildDirs(Path.of("/var/lib/pacman/local"));
            if (pacman > 0) {
                parts.add(pacman + " (pacman)");
            }
            final long dpkg = countOccurrencesInFile(Path.of("/var/lib/dpkg/status"), "Status: install ok installed");
            if (dpkg > 0) {
                parts.add(dpkg + " (dpkg)");
            }
            final long flatpak = countChildDirs(Path.of("/var/lib/flatpak/app"));
            if (flatpak > 0) {
                parts.add(flatpak + " (flatpak)");
            }
            final long snap = countChildDirs(Path.of("/snap"));
            if (snap > 0) {
                parts.add(snap + " (snap)");
            }
        }
        return String.join(", ", parts);
    }

    private long countChildDirs(final Path dir) {
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        try (final Stream<Path> stream = Files.list(dir)) {
            return stream.filter(Files::isDirectory).count();
        } catch (final Throwable ignored) {
            return 0;
        }
    }

    @SuppressWarnings("SameParameterValue")
    private long countOccurrencesInFile(final Path file, final String prefix) {
        if (!Files.isReadable(file)) {
            return 0;
        }
        try (final Stream<String> lines = Files.lines(file)) {
            return lines.filter(l -> l.startsWith(prefix)).count();
        } catch (final Throwable ignored) {
            return 0;
        }
    }

    private String detectShell(final OperatingSystem os) {
        final String envShell = System.getenv("SHELL");
        if (envShell != null && !envShell.isBlank()) {
            return Path.of(envShell).getFileName().toString();
        }
        if (WindowsConsole.isWindows()) {
            // Walk up parent processes quickly to detect PowerShell / cmd / bash
            try {
                OSProcess current = os.getProcess(os.getProcessId());
                for (int i = 0; i < 4 && current != null; i++) {
                    final int parentPid = current.getParentProcessID();
                    if (parentPid <= 0) {
                        break;
                    }
                    final OSProcess parent = os.getProcess(parentPid);
                    if (parent == null) {
                        break;
                    }
                    final String name = parent.getName().toLowerCase(Locale.ROOT);
                    if (name.contains("pwsh")) {
                        return "PowerShell (pwsh)";
                    } else if (name.contains("powershell")) {
                        return "Windows PowerShell";
                    } else if (name.contains("cmd")) {
                        return "Windows Command Prompt";
                    } else if (name.contains("bash")) {
                        return "bash";
                    } else if (name.contains("zsh")) {
                        return "zsh";
                    }
                    current = parent;
                }
            } catch (final Throwable ignored) {
            }
            if (System.getenv("PSModulePath") != null) {
                return "PowerShell";
            }
            final String comspec = System.getenv("COMSPEC");
            if (comspec != null && !comspec.isBlank()) {
                return Path.of(comspec).getFileName().toString();
            }
        }
        return "";
    }

    public static String parseEdidManufacturer(final byte[] edid) {
        if (edid == null || edid.length < 10) {
            return "";
        }
        final int raw = ((edid[8] & 0xFF) << 8) | (edid[9] & 0xFF);
        final int v1 = (raw >> 10) & 0x1F;
        final int v2 = (raw >> 5) & 0x1F;
        final int v3 = raw & 0x1F;
        if (v1 < 1 || v1 > 26 || v2 < 1 || v2 > 26 || v3 < 1 || v3 > 26) {
            return "";
        }
        final String code = new String(new char[]{
                (char) ('@' + v1),
                (char) ('@' + v2),
                (char) ('@' + v3)
        });
        return MONITOR_MANUFACTURERS.getOrDefault(code, code);
    }

    public static int parseEdidRefreshRateHz(final byte[] edid) {
        if (edid == null || edid.length < 72) {
            return 0;
        }
        final int pixelClock10kHz = ((edid[55] & 0xFF) << 8) | (edid[54] & 0xFF);
        if (pixelClock10kHz <= 0) {
            return 0;
        }
        final int hActive = ((edid[58] & 0xF0) << 4) | (edid[56] & 0xFF);
        final int hBlank = ((edid[58] & 0x0F) << 8) | (edid[57] & 0xFF);
        final int vActive = ((edid[61] & 0xF0) << 4) | (edid[59] & 0xFF);
        final int vBlank = ((edid[61] & 0x0F) << 8) | (edid[60] & 0xFF);
        final long totalPixels = (long) (hActive + hBlank) * (vActive + vBlank);
        if (totalPixels <= 0) {
            return 0;
        }
        return (int) Math.round((pixelClock10kHz * 10_000.0) / totalPixels);
    }

    private Map<String, Deque<Integer>> collectLiveRefreshRates() {
        final Map<String, Deque<Integer>> rates = new HashMap<>();
        try {
            if (GraphicsEnvironment.isHeadless()) {
                return rates;
            }
            for (final GraphicsDevice gd : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
                final DisplayMode dm = gd.getDisplayMode();
                if (dm != null && dm.getWidth() > 0 && dm.getHeight() > 0 && dm.getRefreshRate() > 0) {
                    rates.computeIfAbsent(dm.getWidth() + "x" + dm.getHeight(), _ -> new ArrayDeque<>())
                            .add(dm.getRefreshRate());
                }
            }
        } catch (final Throwable ignored) {
        }
        return rates;
    }

    private void addDisplays(final List<InfoLine> lines, final HardwareAbstractionLayer hal) {
        try {
            final Map<String, Deque<Integer>> liveRates = collectLiveRefreshRates();
            final List<Display> displays = hal.getDisplays();
            int index = 0;
            for (final Display d : displays) {
                final byte[] edid = d.getEdid();
                if (edid == null || edid.length < 128) {
                    continue;
                }
                // Parse preferred timing descriptor (bytes 54..71) from EDID
                final int hActive = ((edid[58] & 0xF0) << 4) | (edid[56] & 0xFF);
                final int vActive = ((edid[61] & 0xF0) << 4) | (edid[59] & 0xFF);
                if (hActive > 0 && vActive > 0) {
                    index++;
                    Integer liveHz = null;
                    final Deque<Integer> directRates = liveRates.get(hActive + "x" + vActive);
                    if (directRates != null && !directRates.isEmpty()) {
                        liveHz = directRates.poll();
                    } else {
                        final Deque<Integer> rotatedRates = liveRates.get(vActive + "x" + hActive);
                        if (rotatedRates != null && !rotatedRates.isEmpty()) {
                            liveHz = rotatedRates.poll();
                        }
                    }
                    final int hz = (liveHz != null && liveHz > 0) ? liveHz : parseEdidRefreshRateHz(edid);
                    final String manufacturer = parseEdidManufacturer(edid);
                    final String baseLabel = displays.size() > 1 ? "Display " + index : "Display";
                    final String label = manufacturer.isBlank() ? baseLabel : baseLabel + " (" + manufacturer + ")";
                    final String value = hz > 0 ? hActive + "x" + vActive + " @ " + hz + " Hz" : hActive + "x" + vActive;
                    lines.add(new InfoLine(label, value, "system"));
                }
            }
        } catch (final Throwable ignored) {
        }
    }

    private String detectDe() {
        if (WindowsConsole.isWindows()) {
            return "Fluent";
        }
        final String de = System.getenv("XDG_CURRENT_DESKTOP");
        if (de != null && !de.isBlank()) {
            return de;
        }
        final String session = System.getenv("DESKTOP_SESSION");
        return session == null ? "" : session;
    }

    private String detectWm() {
        if (WindowsConsole.isWindows()) {
            return "Desktop Window Manager";
        }
        final String sessionType = System.getenv("XDG_SESSION_TYPE");
        if (sessionType != null && !sessionType.isBlank()) {
            return sessionType.substring(0, 1).toUpperCase(Locale.ROOT) + sessionType.substring(1);
        }
        return "";
    }

    private String detectTerminal(final OperatingSystem os) {
        final String termProgram = System.getenv("TERM_PROGRAM");
        final String termVersion = System.getenv("TERM_PROGRAM_VERSION");
        if (termProgram != null && !termProgram.isBlank()) {
            return (termVersion != null && !termVersion.isBlank())
                    ? termProgram + " " + termVersion
                    : termProgram;
        }
        if (System.getenv("WT_SESSION") != null) {
            return "Windows Terminal";
        }
        final String konsoleVer = System.getenv("KONSOLE_VERSION");
        if (konsoleVer != null && !konsoleVer.isBlank()) {
            final String formatted = formatKonsoleVersion(konsoleVer.trim());
            return formatted.isBlank() ? "Konsole" : "Konsole " + formatted;
        }
        if (System.getenv("KONSOLE_DBUS_SESSION") != null) {
            return "Konsole";
        }
        if (System.getenv("KITTY_WINDOW_ID") != null || System.getenv("KITTY_PID") != null) {
            return "kitty";
        }
        if (System.getenv("ALACRITTY_SOCKET") != null || System.getenv("ALACRITTY_WINDOW_ID") != null) {
            return "Alacritty";
        }
        if (System.getenv("GHOSTTY_RESOURCES_DIR") != null) {
            return "Ghostty";
        }
        if (System.getenv("WEZTERM_EXECUTABLE") != null) {
            return "WezTerm";
        }
        if (System.getenv("GNOME_TERMINAL_SCREEN") != null || System.getenv("GNOME_TERMINAL_SERVICE") != null) {
            return "GNOME Terminal";
        }
        if (System.getenv("TILIX_ID") != null) {
            return "Tilix";
        }
        if (System.getenv("TERMINOLOGY") != null) {
            return "Terminology";
        }
        if (!WindowsConsole.isWindows()) {
            final String parentTerm = detectTerminalFromParents(os);
            if (!parentTerm.isBlank()) {
                return parentTerm;
            }
        }
        final String term = System.getenv("TERM");
        if (term != null && !term.isBlank()) {
            return term;
        }
        return "";
    }

    private String formatKonsoleVersion(final String raw) {
        if (raw.matches("\\d{6}")) {
            final int major = Integer.parseInt(raw.substring(0, 2));
            final int minor = Integer.parseInt(raw.substring(2, 4));
            final int patch = Integer.parseInt(raw.substring(4, 6));
            return major + "." + minor + "." + patch;
        }
        return raw;
    }

    private String detectTerminalFromParents(final OperatingSystem os) {
        try {
            OSProcess current = os.getProcess(os.getProcessId());
            for (int i = 0; i < 6 && current != null; i++) {
                final int parentPid = current.getParentProcessID();
                if (parentPid <= 0) {
                    break;
                }
                final OSProcess parent = os.getProcess(parentPid);
                if (parent == null) {
                    break;
                }
                final String name = parent.getName().toLowerCase(Locale.ROOT);
                if (name.contains("konsole")) {
                    return "Konsole";
                } else if (name.contains("gnome-terminal")) {
                    return "GNOME Terminal";
                } else if (name.contains("kitty")) {
                    return "kitty";
                } else if (name.contains("alacritty")) {
                    return "Alacritty";
                } else if (name.contains("ghostty")) {
                    return "Ghostty";
                } else if (name.contains("wezterm")) {
                    return "WezTerm";
                } else if (name.equals("foot")) {
                    return "foot";
                } else if (name.contains("tilix")) {
                    return "Tilix";
                } else if (name.contains("terminator")) {
                    return "Terminator";
                } else if (name.contains("xfce4-terminal")) {
                    return "xfce4-terminal";
                } else if (name.contains("mate-terminal")) {
                    return "MATE Terminal";
                } else if (name.contains("ptyxis")) {
                    return "Ptyxis";
                }
                current = parent;
            }
        } catch (final Throwable ignored) {
        }
        return "";
    }

    private String formatCpu(final CentralProcessor cpu) {
        final CentralProcessor.ProcessorIdentifier id = cpu.getProcessorIdentifier();
        final String name = id.getName().replaceAll("\\s+", " ").trim();
        final int physical = cpu.getPhysicalProcessorCount();
        final int logical = cpu.getLogicalProcessorCount();
        String freq = FormatUtil.formatFrequencyGHz(id.getVendorFreq());
        if (freq.isBlank()) {
            freq = FormatUtil.formatFrequencyGHz(cpu.getMaxFreq());
        }
        final StringBuilder sb = new StringBuilder(name);
        sb.append(" (").append(physical).append("C/").append(logical).append("T)");
        if (!freq.isBlank()) {
            sb.append(" @ ").append(freq);
        }
        return sb.toString();
    }

    public static boolean isVirtualGpu(final String name, final String vendor) {
        final String combined = ((name == null ? "" : name) + " " + (vendor == null ? "" : vendor))
                .toLowerCase(Locale.ROOT);
        final String[] virtualTokens = {
                "virtual", "basic display", "basic render", "remote display",
                "indirect display", "mirror driver", "hyper-v video", "parsec",
                "spacedesk", "citrix", "idd sample", "amyuni", "luminoncore",
                "vmware", "virtualbox", "vbox", "innotek", "qxl", "virtio",
                "bochs", "cirrus", "qemu", "llvmpipe", "softpipe", "swrast",
                "lavapipe"
        };
        for (final String token : virtualTokens) {
            if (combined.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private void addGpus(final List<InfoLine> lines, final HardwareAbstractionLayer hal, final boolean listVirtualGpus) {
        final List<String> seenNames = new ArrayList<>();
        for (final GraphicsCard gpu : hal.getGraphicsCards()) {
            final String rawName = gpu.getName() == null ? "" : gpu.getName().trim();
            final boolean isVirtual = isVirtualGpu(rawName, gpu.getVendor());
            if (!listVirtualGpus && isVirtual) {
                continue;
            }
            final String gpuText = formatGpu(gpu);
            if (!gpuText.isBlank()) {
                lines.add(new InfoLine(isVirtual ? "VGPU" : "GPU", gpuText, "hardware"));
                if (!rawName.isBlank()) {
                    seenNames.add(normalizeGpuKey(rawName));
                }
            }
        }

        if (WindowsConsole.isWindows()) {
            if (listVirtualGpus) {
                addWindowsWmiGpus(lines, seenNames);
            }
            return;
        }

        // OSHI on Linux often misses discrete laptop GPUs reported as "3D controller" (e.g., NVIDIA Optimus)
        // or "Display controller" in lspci.
        for (final String lspciLine : FormatUtil.runCommand(1500, "lspci")) {
            final String gpuName = parseLspciGpuName(lspciLine);
            if (gpuName.isBlank()) {
                continue;
            }
            final boolean isVirtual = isVirtualGpu(gpuName, "");
            if (!listVirtualGpus && isVirtual) {
                continue;
            }
            final String key = normalizeGpuKey(gpuName);
            boolean duplicate = false;
            for (final String seen : seenNames) {
                if (!seen.isEmpty() && (key.contains(seen) || seen.contains(key))) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                lines.add(new InfoLine(isVirtual ? "VGPU" : "GPU", gpuName, "hardware"));
                seenNames.add(key);
            }
        }
    }

    private void addWindowsWmiGpus(final List<InfoLine> lines, final List<String> seenNames) {
        try {
            final WmiResult<VideoControllerProperty> result = Win32VideoController.queryVideoController();
            for (int i = 0; i < result.getResultCount(); i++) {
                final String name = WmiUtil.getString(result, VideoControllerProperty.NAME, i).trim();
                if (name.isBlank()) {
                    continue;
                }
                final String key = normalizeGpuKey(name);
                boolean duplicate = false;
                for (final String seen : seenNames) {
                    if (!seen.isEmpty() && (key.contains(seen) || seen.contains(key))) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    final String vendor = WmiUtil.getString(result, VideoControllerProperty.ADAPTERCOMPATIBILITY, i).trim();
                    final String pnpId = WmiUtil.getString(result, VideoControllerProperty.PNPDEVICEID, i).trim();
                    final String upperPnp = pnpId.toUpperCase(Locale.ROOT);
                    final boolean isVirtual = isVirtualGpu(name, vendor)
                            || upperPnp.startsWith("ROOT\\")
                            || upperPnp.startsWith("SWD\\");
                    final long vram = WmiUtil.getUint32asLong(result, VideoControllerProperty.ADAPTERRAM, i);
                    final String gpuText = vram > 0 ? name + " (" + FormatUtil.formatBytes(vram) + ")" : name;
                    lines.add(new InfoLine(isVirtual ? "VGPU" : "GPU", gpuText, "hardware"));
                    seenNames.add(key);
                }
            }
        } catch (final Throwable ignored) {
        }
    }

    static String parseLspciGpuName(final String lspciLine) {
        if (lspciLine == null || lspciLine.isBlank()) {
            return "";
        }
        final String lower = lspciLine.toLowerCase(Locale.ROOT);
        int markerIdx = -1;
        final String[] markers = {"vga compatible controller:", "3d controller:", "display controller:"};
        for (final String marker : markers) {
            final int idx = lower.indexOf(marker);
            if (idx >= 0) {
                markerIdx = idx + marker.length();
                break;
            }
        }
        if (markerIdx < 0) {
            return "";
        }
        String name = lspciLine.substring(markerIdx).trim();
        name = name.replaceAll("\\s*\\(rev\\s+[0-9a-fA-F]+\\)\\s*$", "").trim();
        return name;
    }

    private static String normalizeGpuKey(final String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private String formatGpu(final GraphicsCard gpu) {
        final String name = gpu.getName();
        if (name == null || name.isBlank()) {
            return "";
        }
        final long vram = gpu.getVRam();
        if (vram > 0) {
            return name.trim() + " (" + FormatUtil.formatBytes(vram) + ")";
        }
        return name.trim();
    }

    public static String subvolumeGroupKey(
            final String fsType,
            final String volume,
            final String uuid,
            final String options
    ) {
        final String lowerType = fsType == null ? "" : fsType.trim().toLowerCase(Locale.ROOT);
        final String lowerOptions = options == null ? "" : options.trim().toLowerCase(Locale.ROOT);
        final String cleanVolume = volume == null ? "" : volume.trim();
        final String cleanUuid = uuid == null ? "" : uuid.trim();

        if (lowerType.equals("btrfs") || lowerOptions.contains("subvol=") || lowerOptions.contains("subvolid=")) {
            final String id = !cleanUuid.isBlank()
                    ? cleanUuid.toLowerCase(Locale.ROOT)
                    : cleanVolume.toLowerCase(Locale.ROOT);
            return id.isBlank() ? "" : "btrfs:" + id;
        }
        if (lowerType.equals("zfs")) {
            final int slashIdx = cleanVolume.indexOf('/');
            final String pool = slashIdx >= 0 ? cleanVolume.substring(0, slashIdx) : cleanVolume;
            return pool.isBlank() ? "" : "zfs:" + pool.toLowerCase(Locale.ROOT);
        }
        return "";
    }

    public static boolean isBetterPrimaryMount(final String candidate, final String current) {
        if (current == null || current.isBlank()) {
            return true;
        }
        if (candidate == null || candidate.isBlank()) {
            return false;
        }
        if (candidate.equals("/")) {
            return !current.equals("/");
        }
        if (current.equals("/")) {
            return false;
        }
        return candidate.length() < current.length();
    }

    private void addDisks(
            final List<InfoLine> lines,
            final FileSystem fs,
            final HardwareAbstractionLayer hal,
            final boolean listVirtualDisks,
            final boolean listSubvolumes
    ) {
        try {
            final Set<String> physicalMounts = new HashSet<>();
            final Set<String> physicalUuids = new HashSet<>();
            if (!listVirtualDisks && WindowsConsole.isWindows()) {
                for (final HWDiskStore disk : hal.getDiskStores()) {
                    for (final HWPartition part : disk.getPartitions()) {
                        final String partMount = part.getMountPoint();
                        if (partMount != null && !partMount.isBlank()) {
                            physicalMounts.add(partMount.trim().toLowerCase(Locale.ROOT));
                        }
                        final String uuid = part.getUuid();
                        if (uuid != null && !uuid.isBlank()) {
                            physicalUuids.add(uuid.trim().toLowerCase(Locale.ROOT));
                        }
                    }
                }
            }

            final List<OSFileStore> visibleStores = new ArrayList<>();
            for (final OSFileStore store : fs.getFileStores(true)) {
                final long total = store.getTotalSpace();
                if (total <= 0) {
                    continue;
                }
                final String mount = store.getMount();
                if (mount == null || mount.isBlank()) {
                    continue;
                }
                if (!listVirtualDisks) {
                    if (isVirtualDisk(
                            mount,
                            store.getType(),
                            store.getName(),
                            store.getLabel(),
                            store.getDescription()
                    )) {
                        continue;
                    }
                    if (WindowsConsole.isWindows()
                            && !isBackedByPhysicalDisk(mount, store.getVolume(), physicalMounts, physicalUuids)) {
                        continue;
                    }
                }
                visibleStores.add(store);
            }

            final Map<String, String> primaryMountByGroup = new HashMap<>();
            if (!listSubvolumes) {
                for (final OSFileStore store : visibleStores) {
                    final String groupKey = subvolumeGroupKey(
                            store.getType(),
                            store.getVolume(),
                            store.getUUID(),
                            store.getOptions()
                    );
                    if (groupKey.isEmpty()) {
                        continue;
                    }
                    final String mount = store.getMount();
                    if (isBetterPrimaryMount(mount, primaryMountByGroup.get(groupKey))) {
                        primaryMountByGroup.put(groupKey, mount);
                    }
                }
            }

            final Set<String> emittedGroups = new HashSet<>();
            for (final OSFileStore store : visibleStores) {
                final String mount = store.getMount();
                if (!listSubvolumes) {
                    final String groupKey = subvolumeGroupKey(
                            store.getType(),
                            store.getVolume(),
                            store.getUUID(),
                            store.getOptions()
                    );
                    if (!groupKey.isEmpty()
                            && (!mount.equals(primaryMountByGroup.get(groupKey)) || !emittedGroups.add(groupKey))) {
                        continue;
                    }
                }
                final long total = store.getTotalSpace();
                final long usable = store.getUsableSpace();
                final long used = Math.max(0, total - usable);
                final int pct = FormatUtil.calculatePercent(used, total);
                final String type = store.getType() == null ? "" : store.getType().trim();
                final String suffix = type.isBlank() ? "" : " - " + type;
                lines.add(InfoLine.metered(
                        "Disk (" + mount + ")",
                        FormatUtil.formatBytes(used) + " / " + FormatUtil.formatBytes(total),
                        "storage",
                        pct,
                        suffix
                ));
            }
        } catch (final Throwable ignored) {
        }
    }

    public static boolean isBackedByPhysicalDisk(
            final String mount,
            final String volume,
            final Set<String> physicalMounts,
            final Set<String> physicalUuids
    ) {
        if (physicalMounts.isEmpty() && physicalUuids.isEmpty()) {
            return true;
        }
        final String lowerMount = mount == null ? "" : mount.trim().toLowerCase(Locale.ROOT);
        if (!lowerMount.isEmpty() && physicalMounts.contains(lowerMount)) {
            return true;
        }
        if (volume != null && !volume.isBlank()) {
            final String lowerVolume = volume.toLowerCase(Locale.ROOT);
            for (final String uuid : physicalUuids) {
                if (lowerVolume.contains(uuid)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isVirtualDisk(
            final String mount,
            final String fsType,
            final String name,
            final String label,
            final String description
    ) {
        final String lowerMount = mount == null ? "" : mount.toLowerCase(Locale.ROOT);
        final String lowerType = fsType == null ? "" : fsType.toLowerCase(Locale.ROOT);
        final String lowerName = name == null ? "" : name.toLowerCase(Locale.ROOT);
        final String lowerLabel = label == null ? "" : label.toLowerCase(Locale.ROOT);
        final String lowerDesc = description == null ? "" : description.toLowerCase(Locale.ROOT);

        final String[] pseudoTypes = {
                "tmpfs", "devtmpfs", "squashfs", "overlay", "proc", "sysfs",
                "cgroup", "cgroup2", "autofs", "ramfs", "fuse.lxcfs", "9p",
                "fuse.rclone", "fuse.gvfsd-fuse", "fuse.sshfs", "fuse.s3fs",
                "fuse.gdrive", "fuse.google-drive-ocamlfuse", "fuse.dropbox", "fuse.onedrive"
        };
        for (final String pseudo : pseudoTypes) {
            if (lowerType.equals(pseudo)) {
                return true;
            }
        }

        final String[] linuxVirtualPrefixes = {
                "/proc", "/sys", "/dev", "/run", "/snap",
                "/var/lib/docker", "/var/lib/containers"
        };
        for (final String prefix : linuxVirtualPrefixes) {
            if (lowerMount.startsWith(prefix)) {
                return true;
            }
        }

        final String[] windowsVirtualTokens = {
                "\\\\?\\",
                "\\windows\\containers\\",
                "\\containers\\baseimages\\",
                "\\baselayer",
                "\\docker\\windowsfilter\\",
                "\\programdata\\microsoft\\windows\\containers",
                "\\programdata\\docker\\"
        };
        for (final String token : windowsVirtualTokens) {
            if (lowerMount.contains(token)) {
                return true;
            }
        }

        if (lowerMount.matches("[a-z]:\\\\(programdata|windows)\\\\.+")) {
            return true;
        }

        final String meta = lowerName + " " + lowerLabel + " " + lowerDesc;
        final String[] virtualMetaTokens = {
                "portablebaselayer", "ram disk", "ramdisk", "virtual disk",
                "google drive", "box drive", "pcloud", "rclone", "dokany", "winfsp"
        };
        for (final String token : virtualMetaTokens) {
            if (meta.contains(token)) {
                return true;
            }
        }

        return false;
    }

    public static boolean isDesktopChassisType(final int chassisType) {
        return switch (chassisType) {
            case 3, 4, 5, 6, 7, 13, 15, 16, 17, 23, 24, 35, 36 -> true;
            default -> false;
        };
    }

    private boolean isLinuxDesktopChassis() {
        final Path path = Path.of("/sys/class/dmi/id/chassis_type");
        if (!Files.isReadable(path)) {
            return false;
        }
        try {
            final int chassisType = Integer.parseInt(Files.readString(path).trim());
            return isDesktopChassisType(chassisType);
        } catch (final Throwable ignored) {
            return false;
        }
    }

    public static boolean isRealBattery(
            final double remainingCapacityPercent,
            final int maxCapacity,
            final int currentCapacity,
            final double voltage,
            final boolean charging,
            final boolean discharging,
            final boolean powerOnLine,
            final String deviceName
    ) {
        if (remainingCapacityPercent < 0) {
            return false;
        }
        if (!charging && !discharging && !powerOnLine && currentCapacity <= 0 && maxCapacity <= 1) {
            return false;
        }
        final boolean unknownDevice = deviceName == null || deviceName.isBlank() || deviceName.equalsIgnoreCase("unknown");
        return !(unknownDevice && voltage < 0 && maxCapacity <= 1 && currentCapacity <= 0);
    }

    private void addBattery(final List<InfoLine> lines, final HardwareAbstractionLayer hal) {
        if (WindowsConsole.isWindows() && !WindowsConsole.hasSystemBattery()) {
            return;
        }
        if (!WindowsConsole.isWindows() && isLinuxDesktopChassis()) {
            return;
        }
        try {
            for (final PowerSource ps : hal.getPowerSources()) {
                final double cap = ps.getRemainingCapacityPercent();
                if (!isRealBattery(
                        cap,
                        ps.getMaxCapacity(),
                        ps.getCurrentCapacity(),
                        ps.getVoltage(),
                        ps.isCharging(),
                        ps.isDischarging(),
                        ps.isPowerOnLine(),
                        ps.getDeviceName()
                )) {
                    continue;
                }
                final int pct = Math.clamp(Math.round(cap * 100.0), 0, 100);
                final String status;
                if (ps.isCharging()) {
                    status = "Charging, AC Connected";
                } else if (ps.isPowerOnLine()) {
                    status = "AC Connected";
                } else {
                    status = "Discharging";
                }
                final String label = (ps.getName() != null && !ps.getName().isBlank())
                        ? "Battery (" + ps.getName().trim() + ")"
                        : "Battery";
                lines.add(InfoLine.metered(label, pct + "% [" + status + "]", "extra", pct, ""));
            }
        } catch (final Throwable ignored) {
        }
    }

    public static boolean isMainNetworkInterface(
            final String name,
            final String displayName,
            final String ifAlias,
            final boolean connectorPresent
    ) {
        if (!connectorPresent) {
            return false;
        }
        final String lowerName = name == null ? "" : name.toLowerCase(Locale.ROOT);
        final String lowerDisplay = displayName == null ? "" : displayName.toLowerCase(Locale.ROOT);
        final String lowerAlias = ifAlias == null ? "" : ifAlias.toLowerCase(Locale.ROOT);

        if (lowerName.equals("lo")) {
            return false;
        }
        final String[] virtualPrefixes = {
                "docker", "br-", "veth", "virbr", "vmnet", "vboxnet",
                "tun", "utun", "tap", "wg", "tailscale", "zt",
                "cni", "flannel", "podman", "cali", "cilium", "kube"
        };
        for (final String prefix : virtualPrefixes) {
            if (lowerName.startsWith(prefix)) {
                return false;
            }
        }

        final String combined = lowerDisplay + " " + lowerAlias;
        final String[] virtualKeywords = {
                "vethernet", "hyper-v", "vmware", "virtualbox", "vbox",
                "virtual ethernet", "host-only", "wsl", "docker", "tailscale",
                "wireguard", "zerotier", "tap-windows", "openvpn", "nordlynx",
                "loopback", "teredo", "isatap", "km-test"
        };
        for (final String keyword : virtualKeywords) {
            if (combined.contains(keyword)) {
                return false;
            }
        }
        return true;
    }
    @SuppressWarnings("ExtractMethodRecommender")
    private void addLocalIps(final List<InfoLine> lines, final HardwareAbstractionLayer hal, final boolean listAllEthernets, final boolean hideLocalIps) {
        if (hideLocalIps) return;
        try {
            final List<InfoLine> mainLines = new ArrayList<>();
            final List<InfoLine> allLines = new ArrayList<>();
            for (final NetworkIF net : hal.getNetworkIFs()) {
                final String[] ipv4 = net.getIPv4addr();
                if (ipv4 == null || ipv4.length == 0) {
                    continue;
                }
                final NetworkIF.IfOperStatus status = net.getIfOperStatus();
                final boolean isUpOrUnknown = status == null
                        || status == NetworkIF.IfOperStatus.UP
                        || status == NetworkIF.IfOperStatus.UNKNOWN;
                final boolean isMain = !listAllEthernets
                        && isUpOrUnknown
                        && isMainNetworkInterface(net.getName(), net.getDisplayName(), net.getIfAlias(), net.isConnectorPresent());
                for (final String ip : ipv4) {
                    if (ip == null || ip.isBlank() || ip.startsWith("127.")) {
                        continue;
                    }
                    String ifName = net.getName();
                    if (ifName == null || ifName.isBlank()) {
                        ifName = net.getDisplayName();
                    }
                    final Short[] prefixes = net.getSubnetMasks();
                    final String cidr = (prefixes != null && prefixes.length > 0 && prefixes[0] != null && prefixes[0] > 0)
                            ? "/" + prefixes[0]
                            : "";
                    final InfoLine entry = new InfoLine("Local IP (" + ifName + ")", ip + cidr, "extra");
                    allLines.add(entry);
                    if (isMain) {
                        mainLines.add(entry);
                    }
                }
            }
            if (listAllEthernets || mainLines.isEmpty()) {
                lines.addAll(allLines);
            } else {
                lines.addAll(mainLines);
            }
        } catch (final Throwable ignored) {
        }
    }
}
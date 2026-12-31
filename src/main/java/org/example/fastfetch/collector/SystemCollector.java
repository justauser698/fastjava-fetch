package org.example.fastfetch.collector;

import org.example.fastfetch.logo.LogoRegistry;
import org.example.fastfetch.model.InfoLine;
import org.example.fastfetch.util.FormatUtil;
import org.example.fastfetch.util.WindowsConsole;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.Display;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.hardware.PowerSource;
import oshi.hardware.VirtualMemory;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Collects cross-platform hardware and OS specifications for Windows and Linux using OSHI
 * plus fast, safe environment and filesystem probes.
 */
public final class SystemCollector {

    public record CollectedSystem(
            String title,
            List<InfoLine> lines
    ) {
    }

    public CollectedSystem collect() {
        SystemInfo si = new SystemInfo();
        OperatingSystem os = si.getOperatingSystem();
        HardwareAbstractionLayer hal = si.getHardware();

        String user = detectUser();
        String host = detectHost(os);
        String title = user + "@" + host;

        List<InfoLine> lines = new ArrayList<>();

        // --- OS / System group ---
        lines.add(new InfoLine("OS", formatOs(os), "system"));
        String hostModel = formatHostModel(hal);
        if (!hostModel.isBlank()) {
            lines.add(new InfoLine("Host", hostModel, "system"));
        }
        lines.add(new InfoLine("Kernel", formatKernel(os), "system"));
        lines.add(new InfoLine("Uptime", FormatUtil.formatUptime(os.getSystemUptime()), "system"));

        String packages = detectPackages();
        if (!packages.isBlank()) {
            lines.add(new InfoLine("Packages", packages, "system"));
        }

        String shell = detectShell(os);
        if (!shell.isBlank()) {
            lines.add(new InfoLine("Shell", shell, "system"));
        }

        addDisplays(lines, hal);

        String de = detectDe();
        if (!de.isBlank()) {
            lines.add(new InfoLine("DE", de, "system"));
        }
        String wm = detectWm();
        if (!wm.isBlank()) {
            lines.add(new InfoLine("WM", wm, "system"));
        }
        String terminal = detectTerminal(os);
        if (!terminal.isBlank()) {
            lines.add(new InfoLine("Terminal", terminal, "system"));
        }

        // --- Hardware group ---
        lines.add(new InfoLine("CPU", formatCpu(hal.getProcessor()), "hardware"));

        addGpus(lines, hal);

        GlobalMemory mem = hal.getMemory();
        long memTotal = mem.getTotal();
        long memUsed = memTotal - mem.getAvailable();
        int memPct = FormatUtil.calculatePercent(memUsed, memTotal);
        lines.add(InfoLine.metered(
                "Memory",
                FormatUtil.formatBytes(memUsed) + " / " + FormatUtil.formatBytes(memTotal),
                "hardware",
                memPct,
                ""
        ));

        VirtualMemory vm = mem.getVirtualMemory();
        long swapTotal = vm.getSwapTotal();
        if (swapTotal > 0) {
            long swapUsed = vm.getSwapUsed();
            int swapPct = FormatUtil.calculatePercent(swapUsed, swapTotal);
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
        addDisks(lines, os.getFileSystem());

        // --- Extra / Network group ---
        addBattery(lines, hal);
        addLocalIps(lines, hal);

        String locale = Locale.getDefault().toLanguageTag();
        if (!locale.isBlank()) {
            lines.add(new InfoLine("Locale", locale, "extra"));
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

    private String detectHost(OperatingSystem os) {
        try {
            String host = os.getNetworkParams().getHostName();
            if (host != null && !host.isBlank()) {
                return host;
            }
        } catch (Throwable ignored) {
        }
        String envHost = System.getenv("COMPUTERNAME");
        if (envHost != null && !envHost.isBlank()) {
            return envHost;
        }
        return "localhost";
    }

    private String formatOs(OperatingSystem os) {
        String arch = normalizeArch(System.getProperty("os.arch", ""));
        if (!WindowsConsole.isWindows()) {
            Map<String, String> osRelease = LogoRegistry.readOsRelease();
            String pretty = osRelease.get("PRETTY_NAME");
            if (pretty != null && !pretty.isBlank()) {
                return pretty + (arch.isBlank() ? "" : " " + arch);
            }
        }
        String family = os.getFamily();
        OperatingSystem.OSVersionInfo ver = os.getVersionInfo();
        StringBuilder sb = new StringBuilder();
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

    private String normalizeArch(String raw) {
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "amd64", "x86_64" -> "x86_64";
            case "aarch64", "arm64" -> "aarch64";
            case "x86", "i386", "i686" -> "x86";
            default -> raw;
        };
    }

    private String formatHostModel(HardwareAbstractionLayer hal) {
        try {
            String mfg = hal.getComputerSystem().getManufacturer();
            String model = hal.getComputerSystem().getModel();
            String combined = cleanSystemString(model);
            if (combined.isBlank()) {
                return "";
            }
            String cleanMfg = cleanSystemString(mfg);
            if (!cleanMfg.isBlank() && !combined.toLowerCase(Locale.ROOT).startsWith(cleanMfg.toLowerCase(Locale.ROOT))) {
                return cleanMfg + " " + combined;
            }
            return combined;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private String cleanSystemString(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.isEmpty() || lower.equals("unknown") || lower.equals("none")
                || lower.equals("default string") || lower.contains("to be filled by o.e.m.")
                || lower.equals("system product name") || lower.equals("system manufacturer")) {
            return "";
        }
        return trimmed;
    }

    private String formatKernel(OperatingSystem os) {
        String build = os.getVersionInfo().getBuildNumber();
        if (WindowsConsole.isWindows()) {
            String ver = System.getProperty("os.version", "");
            if (build != null && !build.isBlank()) {
                return ver.isBlank() ? build : ver + "." + build;
            }
            return ver;
        }
        String osName = System.getProperty("os.name", "Linux");
        String osVer = System.getProperty("os.version", "");
        return (osName + " " + osVer).trim();
    }

    private String detectPackages() {
        List<String> parts = new ArrayList<>();
        if (WindowsConsole.isWindows()) {
            long choco = countChildDirs(Path.of("C:\\ProgramData\\chocolatey\\lib"));
            if (choco > 0) {
                parts.add(choco + " (choco)");
            }
            String userHome = System.getProperty("user.home", "");
            if (!userHome.isBlank()) {
                long scoop = countChildDirs(Path.of(userHome, "scoop", "apps"));
                if (scoop > 0) {
                    parts.add(scoop + " (scoop)");
                }
            }
        } else {
            // Fast file-based checks for Linux package managers (no slow subprocesses)
            long pacman = countChildDirs(Path.of("/var/lib/pacman/local"));
            if (pacman > 0) {
                parts.add(pacman + " (pacman)");
            }
            long dpkg = countOccurrencesInFile(Path.of("/var/lib/dpkg/status"), "Status: install ok installed");
            if (dpkg > 0) {
                parts.add(dpkg + " (dpkg)");
            }
            long flatpak = countChildDirs(Path.of("/var/lib/flatpak/app"));
            if (flatpak > 0) {
                parts.add(flatpak + " (flatpak)");
            }
            long snap = countChildDirs(Path.of("/snap"));
            if (snap > 0) {
                parts.add(snap + " (snap)");
            }
        }
        return String.join(", ", parts);
    }

    private long countChildDirs(Path dir) {
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.filter(Files::isDirectory).count();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private long countOccurrencesInFile(Path file, String prefix) {
        if (!Files.isReadable(file)) {
            return 0;
        }
        try (Stream<String> lines = Files.lines(file)) {
            return lines.filter(l -> l.startsWith(prefix)).count();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private String detectShell(OperatingSystem os) {
        String envShell = System.getenv("SHELL");
        if (envShell != null && !envShell.isBlank()) {
            return Path.of(envShell).getFileName().toString();
        }
        if (WindowsConsole.isWindows()) {
            // Walk up parent processes quickly to detect PowerShell / cmd / bash
            try {
                OSProcess current = os.getProcess(os.getProcessId());
                for (int i = 0; i < 4 && current != null; i++) {
                    int parentPid = current.getParentProcessID();
                    if (parentPid <= 0) {
                        break;
                    }
                    OSProcess parent = os.getProcess(parentPid);
                    if (parent == null) {
                        break;
                    }
                    String name = parent.getName().toLowerCase(Locale.ROOT);
                    if (name.contains("pwsh")) {
                        return "PowerShell (pwsh)";
                    } else if (name.contains("powershell")) {
                        return "Windows PowerShell";
                    } else if (name.contains("cmd")) {
                        return "cmd.exe";
                    } else if (name.contains("bash")) {
                        return "bash";
                    } else if (name.contains("zsh")) {
                        return "zsh";
                    }
                    current = parent;
                }
            } catch (Throwable ignored) {
            }
            if (System.getenv("PSModulePath") != null) {
                return "PowerShell";
            }
            String comspec = System.getenv("COMSPEC");
            if (comspec != null && !comspec.isBlank()) {
                return Path.of(comspec).getFileName().toString();
            }
        }
        return "";
    }

    private void addDisplays(List<InfoLine> lines, HardwareAbstractionLayer hal) {
        try {
            List<Display> displays = hal.getDisplays();
            int index = 0;
            for (Display d : displays) {
                byte[] edid = d.getEdid();
                if (edid == null || edid.length < 128) {
                    continue;
                }
                // Parse preferred timing descriptor (bytes 54..71) from EDID
                int hActive = ((edid[58] & 0xF0) << 4) | (edid[56] & 0xFF);
                int vActive = ((edid[61] & 0xF0) << 4) | (edid[59] & 0xFF);
                if (hActive > 0 && vActive > 0) {
                    index++;
                    String label = displays.size() > 1 ? "Display " + index : "Display";
                    lines.add(new InfoLine(label, hActive + "x" + vActive, "system"));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private String detectDe() {
        if (WindowsConsole.isWindows()) {
            return "Fluent";
        }
        String de = System.getenv("XDG_CURRENT_DESKTOP");
        if (de != null && !de.isBlank()) {
            return de;
        }
        String session = System.getenv("DESKTOP_SESSION");
        return session == null ? "" : session;
    }

    private String detectWm() {
        if (WindowsConsole.isWindows()) {
            return "Desktop Window Manager";
        }
        String sessionType = System.getenv("XDG_SESSION_TYPE");
        if (sessionType != null && !sessionType.isBlank()) {
            return sessionType.substring(0, 1).toUpperCase(Locale.ROOT) + sessionType.substring(1);
        }
        return "";
    }

    private String detectTerminal(OperatingSystem os) {
        String termProgram = System.getenv("TERM_PROGRAM");
        String termVersion = System.getenv("TERM_PROGRAM_VERSION");
        if (termProgram != null && !termProgram.isBlank()) {
            return (termVersion != null && !termVersion.isBlank())
                    ? termProgram + " " + termVersion
                    : termProgram;
        }
        if (System.getenv("WT_SESSION") != null) {
            return "Windows Terminal";
        }
        String konsoleVer = System.getenv("KONSOLE_VERSION");
        if (konsoleVer != null && !konsoleVer.isBlank()) {
            String formatted = formatKonsoleVersion(konsoleVer.trim());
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
            String parentTerm = detectTerminalFromParents(os);
            if (!parentTerm.isBlank()) {
                return parentTerm;
            }
        }
        String term = System.getenv("TERM");
        if (term != null && !term.isBlank()) {
            return term;
        }
        return "";
    }

    private String formatKonsoleVersion(String raw) {
        if (raw.matches("\\d{6}")) {
            int major = Integer.parseInt(raw.substring(0, 2));
            int minor = Integer.parseInt(raw.substring(2, 4));
            int patch = Integer.parseInt(raw.substring(4, 6));
            return major + "." + minor + "." + patch;
        }
        return raw;
    }

    private String detectTerminalFromParents(OperatingSystem os) {
        try {
            OSProcess current = os.getProcess(os.getProcessId());
            for (int i = 0; i < 6 && current != null; i++) {
                int parentPid = current.getParentProcessID();
                if (parentPid <= 0) {
                    break;
                }
                OSProcess parent = os.getProcess(parentPid);
                if (parent == null) {
                    break;
                }
                String name = parent.getName().toLowerCase(Locale.ROOT);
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
        } catch (Throwable ignored) {
        }
        return "";
    }

    private String formatCpu(CentralProcessor cpu) {
        CentralProcessor.ProcessorIdentifier id = cpu.getProcessorIdentifier();
        String name = id.getName().replaceAll("\\s+", " ").trim();
        int physical = cpu.getPhysicalProcessorCount();
        int logical = cpu.getLogicalProcessorCount();
        String freq = FormatUtil.formatFrequencyGHz(id.getVendorFreq());
        if (freq.isBlank()) {
            freq = FormatUtil.formatFrequencyGHz(cpu.getMaxFreq());
        }
        StringBuilder sb = new StringBuilder(name);
        sb.append(" (").append(physical).append("C/").append(logical).append("T)");
        if (!freq.isBlank()) {
            sb.append(" @ ").append(freq);
        }
        return sb.toString();
    }

    private void addGpus(List<InfoLine> lines, HardwareAbstractionLayer hal) {
        List<String> seenNames = new ArrayList<>();
        for (GraphicsCard gpu : hal.getGraphicsCards()) {
            String rawName = gpu.getName() == null ? "" : gpu.getName().trim();
            String gpuText = formatGpu(gpu);
            if (!gpuText.isBlank()) {
                lines.add(new InfoLine("GPU", gpuText, "hardware"));
                if (!rawName.isBlank()) {
                    seenNames.add(normalizeGpuKey(rawName));
                }
            }
        }

        if (WindowsConsole.isWindows()) {
            return;
        }

        // OSHI on Linux often misses discrete laptop GPUs reported as "3D controller" (e.g., NVIDIA Optimus)
        // or "Display controller" in lspci.
        for (String lspciLine : FormatUtil.runCommand(1500, "lspci")) {
            String gpuName = parseLspciGpuName(lspciLine);
            if (gpuName.isBlank()) {
                continue;
            }
            String key = normalizeGpuKey(gpuName);
            boolean duplicate = false;
            for (String seen : seenNames) {
                if (!seen.isEmpty() && (key.contains(seen) || seen.contains(key))) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                lines.add(new InfoLine("GPU", gpuName, "hardware"));
                seenNames.add(key);
            }
        }
    }

    static String parseLspciGpuName(String lspciLine) {
        if (lspciLine == null || lspciLine.isBlank()) {
            return "";
        }
        String lower = lspciLine.toLowerCase(Locale.ROOT);
        int markerIdx = -1;
        String[] markers = {"vga compatible controller:", "3d controller:", "display controller:"};
        for (String marker : markers) {
            int idx = lower.indexOf(marker);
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

    private static String normalizeGpuKey(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private String formatGpu(GraphicsCard gpu) {
        String name = gpu.getName();
        if (name == null || name.isBlank()) {
            return "";
        }
        long vram = gpu.getVRam();
        if (vram > 0) {
            return name.trim() + " (" + FormatUtil.formatBytes(vram) + ")";
        }
        return name.trim();
    }

    private void addDisks(List<InfoLine> lines, FileSystem fs) {
        try {
            List<OSFileStore> stores = fs.getFileStores(true);
            for (OSFileStore store : stores) {
                long total = store.getTotalSpace();
                if (total <= 0) {
                    continue;
                }
                String mount = store.getMount();
                if (mount == null || mount.isBlank()) {
                    continue;
                }
                // Filter out pseudo/virtual mounts on Linux
                if (!WindowsConsole.isWindows() && isVirtualMount(mount, store.getType())) {
                    continue;
                }
                long usable = store.getUsableSpace();
                long used = Math.max(0, total - usable);
                int pct = FormatUtil.calculatePercent(used, total);
                String type = store.getType() == null ? "" : store.getType().trim();
                String suffix = type.isBlank() ? "" : " - " + type;
                lines.add(InfoLine.metered(
                        "Disk (" + mount + ")",
                        FormatUtil.formatBytes(used) + " / " + FormatUtil.formatBytes(total),
                        "storage",
                        pct,
                        suffix
                ));
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isVirtualMount(String mount, String fsType) {
        String lowerType = fsType == null ? "" : fsType.toLowerCase(Locale.ROOT);
        if (lowerType.equals("tmpfs") || lowerType.equals("devtmpfs") || lowerType.equals("squashfs")
                || lowerType.equals("overlay") || lowerType.equals("proc") || lowerType.equals("sysfs")) {
            return true;
        }
        return mount.startsWith("/proc") || mount.startsWith("/sys")
                || mount.startsWith("/dev") || mount.startsWith("/run")
                || mount.startsWith("/snap");
    }

    private void addBattery(List<InfoLine> lines, HardwareAbstractionLayer hal) {
        try {
            for (PowerSource ps : hal.getPowerSources()) {
                double cap = ps.getRemainingCapacityPercent();
                if (cap < 0) {
                    continue;
                }
                int pct = (int) Math.clamp(Math.round(cap * 100.0), 0, 100);
                String status;
                if (ps.isCharging()) {
                    status = "Charging, AC Connected";
                } else if (ps.isPowerOnLine()) {
                    status = "AC Connected";
                } else {
                    status = "Discharging";
                }
                String label = (ps.getName() != null && !ps.getName().isBlank())
                        ? "Battery (" + ps.getName().trim() + ")"
                        : "Battery";
                lines.add(InfoLine.metered(label, pct + "% [" + status + "]", "extra", pct, ""));
            }
        } catch (Throwable ignored) {
        }
    }

    private void addLocalIps(List<InfoLine> lines, HardwareAbstractionLayer hal) {
        try {
            for (NetworkIF net : hal.getNetworkIFs()) {
                String[] ipv4 = net.getIPv4addr();
                if (ipv4 == null || ipv4.length == 0) {
                    continue;
                }
                for (String ip : ipv4) {
                    if (ip == null || ip.isBlank() || ip.startsWith("127.")) {
                        continue;
                    }
                    String ifName = net.getName();
                    if (ifName == null || ifName.isBlank()) {
                        ifName = net.getDisplayName();
                    }
                    Short[] prefixes = net.getSubnetMasks();
                    String cidr = (prefixes != null && prefixes.length > 0 && prefixes[0] != null && prefixes[0] > 0)
                            ? "/" + prefixes[0]
                            : "";
                    lines.add(new InfoLine("Local IP (" + ifName + ")", ip + cidr, "extra"));
                }
            }
        } catch (Throwable ignored) {
        }
    }
}

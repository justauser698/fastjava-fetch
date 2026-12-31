package com.evilboi.fastjavafetch;

import com.evilboi.fastjavafetch.collector.SystemCollector;
import com.evilboi.fastjavafetch.collector.SystemCollector.CollectedSystem;
import com.evilboi.fastjavafetch.logo.LogoRegistry;
import com.evilboi.fastjavafetch.model.InfoLine;
import com.evilboi.fastjavafetch.model.Logo;
import com.evilboi.fastjavafetch.render.Ansi;
import com.evilboi.fastjavafetch.render.FastFetchRenderer;
import com.evilboi.fastjavafetch.render.FastFetchRenderer.Style;
import com.evilboi.fastjavafetch.util.FormatUtil;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class FastFetchTest {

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
        final Ansi ansi = new Ansi(true);
        final String colored = ansi.bold("Hello", Ansi.BRIGHT_CYAN);
        assertEquals(5, Ansi.visibleLength(colored));
    }

    @Test
    void logoRegistryReturnsBuiltInsAndSupportsNone() {
        assertNotNull(LogoRegistry.get("windows"));
        assertNotNull(LogoRegistry.get("windows10"));
        assertNotNull(LogoRegistry.get("windows7"));
        assertNotNull(LogoRegistry.get("arch"));
        assertNotNull(LogoRegistry.get("ubuntu"));
        assertNotNull(LogoRegistry.get("mint"));
        assertNotNull(LogoRegistry.get("debian"));
        assertNotNull(LogoRegistry.get("fedora"));
        assertNotNull(LogoRegistry.get("linux"));
        assertNull(LogoRegistry.get("none"));
    }

    @Test
    void rendererOutputsClassicAndBoxedLayouts() {
        final Logo logo = LogoRegistry.get("ubuntu");
        final CollectedSystem system = new CollectedSystem("user@host", List.of(
                new InfoLine("OS", "Ubuntu 24.04 x86_64", "system"),
                InfoLine.metered("Memory", "8.00 GiB / 16.00 GiB", "hardware", 50, "")
        ));

        final String classic = new FastFetchRenderer(new Ansi(false), Style.CLASSIC, false, true).render(logo, system);
        assertTrue(classic.contains("user@host"));
        assertTrue(classic.contains("OS: Ubuntu 24.04 x86_64"));
        assertTrue(classic.contains("(50%)"));

        final String boxed = new FastFetchRenderer(new Ansi(false), Style.BOXED, true, false).render(logo, system);
        assertTrue(boxed.contains("┌"));
        assertTrue(boxed.contains("└"));
        assertTrue(boxed.contains("Memory"));
    }

    @Test
    void windowsLogoAvoidsAsciiSlashHyperlinksAndSpecsAreHighlighted() {
        final Logo windows = LogoRegistry.get("windows");
        assertNotNull(windows);
        for (final String line : windows.lines()) {
            assertTrue(!line.contains("/"), "Windows logo should not contain ASCII '/' characters");
        }

        final CollectedSystem system = new CollectedSystem("user@host", List.of(
                new InfoLine("OS", "Windows 11 x86_64", "system"),
                new InfoLine("Kernel", "10.0.26300", "system")
        ));
        final String rendered = new FastFetchRenderer(new Ansi(true), Style.CLASSIC, false, false).render(windows, system);
        final String firstLogoLine = windows.lines().get(0);
        assertTrue(rendered.contains(Ansi.WIN_BLUE + firstLogoLine + Ansi.RESET));
        assertTrue(!rendered.contains(Ansi.BOLD + Ansi.WIN_BLUE + firstLogoLine));
        assertTrue(rendered.contains(Ansi.BOLD + Ansi.BRIGHT_CYAN + "Kernel:" + Ansi.RESET));
        assertTrue(rendered.contains(Ansi.BRIGHT_WHITE + "10.0.26300" + Ansi.RESET));
    }

    @Test
    void windows10LogoIsDistinctAndAutoDetected() {
        final Logo windows11 = LogoRegistry.get("windows");
        final Logo windows10 = LogoRegistry.get("windows10");
        assertNotNull(windows11);
        assertNotNull(windows10);
        assertEquals("windows10", windows10.id());
        assertEquals("Windows 10", windows10.displayName());
        assertNotEquals(windows11.lines(), windows10.lines());

        for (final String line : windows10.lines()) {
            assertEquals(35, Ansi.visibleLength(line), "Every Windows 10 logo line should be 35 chars wide");
            assertTrue(!line.contains("/"), "Windows 10 logo should not contain ASCII '/' characters");
        }

        assertEquals("windows10", LogoRegistry.get("win10").id());
        assertEquals("windows10", LogoRegistry.get("windows-10").id());
        assertEquals("windows", LogoRegistry.get("windows11").id());
        assertEquals("windows", LogoRegistry.get("win11").id());

        assertEquals("windows10", LogoRegistry.detectWindowsLogo("Windows 10").id());
        assertEquals("windows10", LogoRegistry.detectWindowsLogo("Windows 8.1").id());
        assertEquals("windows", LogoRegistry.detectWindowsLogo("Windows 11").id());
    }

    @Test
    void windows7LogoIsRegisteredAndAutoDetected() {
        final Logo windows11 = LogoRegistry.get("windows");
        final Logo windows10 = LogoRegistry.get("windows10");
        final Logo windows7 = LogoRegistry.get("windows7");
        assertNotNull(windows7);
        assertEquals("windows7", windows7.id());
        assertEquals("Windows 7", windows7.displayName());
        assertEquals(Ansi.WIN7_BLUE, windows7.primaryColor());
        assertEquals(16, windows7.lines().size());
        assertNotEquals(windows11.lines(), windows7.lines());
        assertNotEquals(windows10.lines(), windows7.lines());

        for (final String line : windows7.lines()) {
            assertEquals(38, Ansi.visibleLength(line), "Every Windows 7 logo line should be 38 chars wide");
            assertTrue(!line.contains("/"), "Windows 7 logo should not contain ASCII '/' characters");
        }

        assertEquals("windows7", LogoRegistry.get("win7").id());
        assertEquals("windows7", LogoRegistry.get("windows-7").id());
        assertEquals("windows7", LogoRegistry.get("windows_7").id());
        assertEquals("windows7", LogoRegistry.get("windows 7").id());

        assertEquals("windows7", LogoRegistry.detectWindowsLogo("Windows 7").id());
        assertEquals("windows7", LogoRegistry.detectWindowsLogo("Windows Vista").id());
    }

    @Test
    void linuxMintLogoIsRegisteredAndAutoDetectedBeforeUbuntuAndDebian() {
        final Logo mint = LogoRegistry.get("mint");
        assertNotNull(mint);
        assertEquals("mint", mint.id());
        assertEquals("Linux Mint", mint.displayName());
        assertEquals(Ansi.MINT_GREEN, mint.primaryColor());
        assertEquals(19, mint.lines().size());

        for (final String line : mint.lines()) {
            assertEquals(40, Ansi.visibleLength(line), "Every Linux Mint logo line should be 40 chars wide");
            assertTrue(!line.contains("/"), "Linux Mint logo should not contain ASCII '/' characters");
        }

        assertEquals("mint", LogoRegistry.get("linuxmint").id());
        assertEquals("mint", LogoRegistry.get("linux-mint").id());
        assertEquals("mint", LogoRegistry.get("lmde").id());

        assertEquals("mint", LogoRegistry.detectLinuxLogo(Map.of(
                "ID", "linuxmint",
                "ID_LIKE", "ubuntu debian",
                "PRETTY_NAME", "Linux Mint 22"
        )).id());
        assertEquals("mint", LogoRegistry.detectLinuxLogo(Map.of(
                "ID", "linuxmint",
                "ID_LIKE", "debian",
                "PRETTY_NAME", "LMDE 6 (faye)"
        )).id());
        assertEquals("ubuntu", LogoRegistry.detectLinuxLogo(Map.of(
                "ID", "ubuntu",
                "ID_LIKE", "debian"
        )).id());
    }

    @Test
    void mainNetworkInterfaceFilterExcludesVirtualAdapters() {
        assertTrue(SystemCollector.isMainNetworkInterface(
                "ethernet_32770",
                "Realtek Gaming 2.5GbE Family Controller",
                "Ethernet",
                true
        ));
        assertTrue(SystemCollector.isMainNetworkInterface("enp3s0", "enp3s0", "", true));
        assertTrue(SystemCollector.isMainNetworkInterface("wlan0", "wlan0", "", true));

        assertFalse(SystemCollector.isMainNetworkInterface(
                "ethernet_32770",
                "Realtek Gaming 2.5GbE Family Controller",
                "Ethernet",
                false
        ));
        assertFalse(SystemCollector.isMainNetworkInterface(
                "ethernet_32774",
                "Hyper-V Virtual Ethernet Adapter",
                "vEthernet (Ethernet)",
                false
        ));
        assertFalse(SystemCollector.isMainNetworkInterface(
                "ethernet_32777",
                "VMware Virtual Ethernet Adapter for VMnet1",
                "VMware Network Adapter VMnet1",
                true
        ));
        assertFalse(SystemCollector.isMainNetworkInterface(
                "ethernet_32780",
                "VirtualBox Host-Only Ethernet Adapter",
                "Ethernet 2",
                true
        ));

        for (final String linuxVirtual : List.of("docker0", "br-1234", "veth9a8b", "virbr0", "tailscale0", "wg0")) {
            assertFalse(
                    SystemCollector.isMainNetworkInterface(linuxVirtual, linuxVirtual, "", true),
                    "Expected virtual interface to be filtered out: " + linuxVirtual
            );
        }
    }

    @Test
    void virtualDiskFilterExcludesContainerAndPseudoMounts() {
        assertTrue(SystemCollector.isVirtualDisk(
                "C:\\ProgramData\\Microsoft\\Windows\\Containers\\BaseImages\\cbfc0274-f82d-4ec6-965f-3aeaafccd154\\BaseLayer\\",
                "NTFS",
                "PortableBaseLayer (C:\\ProgramData\\Microsoft\\Windows\\Containers\\BaseImages\\cbfc0274-f82d-4ec6-965f-3aeaafccd154\\BaseLayer\\)",
                "PortableBaseLayer",
                "Fixed drive"
        ));
        assertTrue(SystemCollector.isVirtualDisk(
                "\\\\?\\Volume{629458e4-0000-0000-0000-010000000000}\\",
                "NTFS",
                "",
                "",
                "Fixed drive"
        ));
        assertTrue(SystemCollector.isVirtualDisk(
                "C:\\ProgramData\\docker\\windowsfilter\\abc123\\",
                "NTFS",
                "",
                "",
                "Fixed drive"
        ));
        assertTrue(SystemCollector.isVirtualDisk("/run/user/1000", "tmpfs", "tmpfs", "", "Mount"));
        assertTrue(SystemCollector.isVirtualDisk("/snap/core/1", "squashfs", "loop0", "", "Mount"));
        assertTrue(SystemCollector.isVirtualDisk("/var/lib/docker/overlay2/abc", "overlay", "overlay", "", "Mount"));
        assertTrue(SystemCollector.isVirtualDisk("/mnt/gdrive", "fuse.rclone", "gdrive:", "", "Mount"));
        assertTrue(SystemCollector.isVirtualDisk("P:\\", "FAT32", "Local Fixed Disk (P:)", "Google Drive", "Fixed drive"));

        assertFalse(SystemCollector.isVirtualDisk("C:\\", "NTFS", "Local Fixed Disk (C:)", "Sussy", "Fixed drive"));
        assertFalse(SystemCollector.isVirtualDisk("W:\\", "NTFS", "Local Fixed Disk (W:)", "Absolute", "Fixed drive"));
        assertFalse(SystemCollector.isVirtualDisk("/", "ext4", "/dev/nvme0n1p2", "", "Local Disk"));
        assertFalse(SystemCollector.isVirtualDisk("/home", "btrfs", "/dev/nvme0n1p3", "", "Local Disk"));

        final Set<String> physicalMounts = Set.of("c:\\");
        final Set<String> physicalUuids = Set.of("c8859896-b576-4515-8e80-9d68139e5137");
        assertTrue(SystemCollector.isBackedByPhysicalDisk("C:\\", "\\\\?\\Volume{other}\\", physicalMounts, physicalUuids));
        assertTrue(SystemCollector.isBackedByPhysicalDisk("W:\\", "\\\\?\\Volume{c8859896-b576-4515-8e80-9d68139e5137}\\", physicalMounts, physicalUuids));
        assertFalse(SystemCollector.isBackedByPhysicalDisk("P:\\", "\\\\?\\Volume{cd1994d6-03dc-11f2-88eb-10ffe0cbedc9}\\", physicalMounts, physicalUuids));
        assertTrue(SystemCollector.isBackedByPhysicalDisk("P:\\", "\\\\?\\Volume{cd1994d6-03dc-11f2-88eb-10ffe0cbedc9}\\", Set.of(), Set.of()));
    }

    @Test
    void desktopChassisAndPhantomBatteryAreFilteredOut() {
        assertTrue(SystemCollector.isDesktopChassisType(3));
        assertTrue(SystemCollector.isDesktopChassisType(6));
        assertTrue(SystemCollector.isDesktopChassisType(7));
        assertTrue(SystemCollector.isDesktopChassisType(13));
        assertTrue(SystemCollector.isDesktopChassisType(35));

        assertFalse(SystemCollector.isDesktopChassisType(9));
        assertFalse(SystemCollector.isDesktopChassisType(10));
        assertFalse(SystemCollector.isDesktopChassisType(30));
        assertFalse(SystemCollector.isDesktopChassisType(31));

        assertFalse(SystemCollector.isRealBattery(1.0, 1, 0, -1.0, false, false, false, "unknown"));
        assertFalse(SystemCollector.isRealBattery(-1.0, 50000, 40000, 12.1, false, true, false, "BAT0"));
        assertTrue(SystemCollector.isRealBattery(0.85, 50000, 42500, 12.4, false, true, false, "BAT0"));
        assertTrue(SystemCollector.isRealBattery(1.0, 100, 100, -1.0, false, false, true, "BAT0"));
    }

    @Test
    void edidParserExtractsManufacturerAndRefreshRate() {
        final byte[] lgEdid = new byte[128];
        lgEdid[8] = 0x1E;
        lgEdid[9] = 0x6D;
        // 2560x1440 @ 144 Hz (pclk=60425, hActive=2560, hBlank=160, vActive=1440, vBlank=102)
        lgEdid[54] = (byte) (60425 & 0xFF);
        lgEdid[55] = (byte) ((60425 >> 8) & 0xFF);
        lgEdid[56] = (byte) (2560 & 0xFF);
        lgEdid[57] = (byte) (160 & 0xFF);
        lgEdid[58] = (byte) (((2560 >> 4) & 0xF0) | ((160 >> 8) & 0x0F));
        lgEdid[59] = (byte) (1440 & 0xFF);
        lgEdid[60] = (byte) (102 & 0xFF);
        lgEdid[61] = (byte) (((1440 >> 4) & 0xF0) | ((102 >> 8) & 0x0F));
        assertEquals("LG", SystemCollector.parseEdidManufacturer(lgEdid));
        assertEquals(144, SystemCollector.parseEdidRefreshRateHz(lgEdid));

        final byte[] phlEdid = new byte[128];
        phlEdid[8] = 0x41;
        phlEdid[9] = 0x0C;
        // 1920x1080 @ 60 Hz (pclk=14850, hActive=1920, hBlank=280, vActive=1080, vBlank=45)
        phlEdid[54] = (byte) (14850 & 0xFF);
        phlEdid[55] = (byte) ((14850 >> 8) & 0xFF);
        phlEdid[56] = (byte) (1920 & 0xFF);
        phlEdid[57] = (byte) (280 & 0xFF);
        phlEdid[58] = (byte) (((1920 >> 4) & 0xF0) | ((280 >> 8) & 0x0F));
        phlEdid[59] = (byte) (1080 & 0xFF);
        phlEdid[60] = (byte) (45 & 0xFF);
        phlEdid[61] = (byte) (((1080 >> 4) & 0xF0) | ((45 >> 8) & 0x0F));
        assertEquals("Philips", SystemCollector.parseEdidManufacturer(phlEdid));
        assertEquals(60, SystemCollector.parseEdidRefreshRateHz(phlEdid));

        final byte[] unknownMfg = new byte[10];
        unknownMfg[8] = 0x63;
        unknownMfg[9] = 0x3A;
        assertEquals("XYZ", SystemCollector.parseEdidManufacturer(unknownMfg));

        assertEquals("", SystemCollector.parseEdidManufacturer(null));
        assertEquals("", SystemCollector.parseEdidManufacturer(new byte[5]));
        assertEquals(0, SystemCollector.parseEdidRefreshRateHz(null));
        assertEquals(0, SystemCollector.parseEdidRefreshRateHz(new byte[10]));
    }

    @Test
    void virtualGpuFilterExcludesSoftwareAndVirtualAdapters() {
        assertFalse(SystemCollector.isVirtualGpu("Intel(R) Arc(TM) A770 Graphics", "Intel Corporation"));
        assertFalse(SystemCollector.isVirtualGpu("AMD Radeon RX 7600 XT", "Advanced Micro Devices, Inc."));
        assertFalse(SystemCollector.isVirtualGpu("NVIDIA GeForce RTX 4080", "NVIDIA"));
        assertFalse(SystemCollector.isVirtualGpu("Intel(R) UHD Graphics 770", "Intel Corporation"));

        assertTrue(SystemCollector.isVirtualGpu("Microsoft Basic Display Adapter", "(Standard display types)"));
        assertTrue(SystemCollector.isVirtualGpu("Parsec Virtual Display Adapter", "Parsec Cloud, Inc."));
        assertTrue(SystemCollector.isVirtualGpu("Virtual Desktop Monitor", "Virtual Desktop, Inc."));
        assertTrue(SystemCollector.isVirtualGpu("VMware SVGA 3D", "VMware, Inc."));
        assertTrue(SystemCollector.isVirtualGpu("VirtualBox Graphics Adapter", "innotek GmbH"));
        assertTrue(SystemCollector.isVirtualGpu("Red Hat, Inc. Virtio GPU", ""));
        assertTrue(SystemCollector.isVirtualGpu("llvmpipe", "Mesa"));
        assertTrue(SystemCollector.isVirtualGpu("spacedesk Graphics Adapter", "datronicsoft"));
    }

    @Test
    void hostManufacturerAndModelCombinationHandlesPlaceholdersAndFallbacks() {
        assertEquals(
                "innotek GmbH VirtualBox",
                SystemCollector.combineHostManufacturerAndModel("innotek GmbH", "VirtualBox")
        );
        assertEquals(
                "Gigabyte Technology Co., Ltd. Z790 D",
                SystemCollector.combineHostManufacturerAndModel("Gigabyte Technology Co., Ltd.", "Z790 D")
        );
        assertEquals(
                "Lenovo ThinkPad X1",
                SystemCollector.combineHostManufacturerAndModel("Lenovo", "Lenovo ThinkPad X1")
        );
        assertEquals(
                "innotek GmbH",
                SystemCollector.combineHostManufacturerAndModel("innotek GmbH", "unknown")
        );
        assertEquals(
                "",
                SystemCollector.combineHostManufacturerAndModel("Default string", "To be filled by O.E.M.")
        );
        assertEquals(
                "",
                SystemCollector.combineHostManufacturerAndModel("unknown", "unknown")
        );
    }

    @Test
    void subvolumeGroupingAndPrimaryMountSelection() {
        final String rootKey = SystemCollector.subvolumeGroupKey("btrfs", "/dev/sda2", "abc-123", "rw,relatime,subvol=/@");
        final String homeKey = SystemCollector.subvolumeGroupKey("btrfs", "/dev/sda2", "abc-123", "rw,relatime,subvol=/@home");
        final String logKey = SystemCollector.subvolumeGroupKey("btrfs", "/dev/sda2", "abc-123", "rw,relatime,subvol=/@var/log");
        assertEquals("btrfs:abc-123", rootKey);
        assertEquals(rootKey, homeKey);
        assertEquals(rootKey, logKey);

        assertEquals(
                "btrfs:/dev/sda2",
                SystemCollector.subvolumeGroupKey("btrfs", "/dev/sda2", "", "rw,subvol=/@")
        );
        assertEquals(
                "zfs:rpool",
                SystemCollector.subvolumeGroupKey("zfs", "rpool/ROOT/default", "", "rw")
        );
        assertEquals(
                "zfs:rpool",
                SystemCollector.subvolumeGroupKey("zfs", "rpool/home", "", "rw")
        );

        assertEquals("", SystemCollector.subvolumeGroupKey("vfat", "/dev/sda1", "1234-ABCD", "rw"));
        assertEquals("", SystemCollector.subvolumeGroupKey("ext4", "/dev/nvme0n1p2", "uuid-1", "rw"));
        assertEquals("", SystemCollector.subvolumeGroupKey("NTFS", "\\\\?\\Volume{xyz}\\", "xyz", ""));

        assertTrue(SystemCollector.isBetterPrimaryMount("/", null));
        assertTrue(SystemCollector.isBetterPrimaryMount("/", "/home"));
        assertFalse(SystemCollector.isBetterPrimaryMount("/var/log", "/"));
        assertFalse(SystemCollector.isBetterPrimaryMount("/", "/"));
        assertTrue(SystemCollector.isBetterPrimaryMount("/var", "/var/log"));
        assertFalse(SystemCollector.isBetterPrimaryMount("/var/cache/pacman/pkg", "/home"));
    }
}

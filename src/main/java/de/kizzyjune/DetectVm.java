package de.kizzyjune;

import oshi.SystemInfo;
import oshi.hardware.HardwareAbstractionLayer;

import java.util.Locale;

public final class DetectVm {
    public static boolean isVm() {
        final SystemInfo sysinf = new SystemInfo();
        final HardwareAbstractionLayer hal = sysinf.getHardware();
        if (hal.getComputerSystem().getManufacturer().toLowerCase(Locale.ROOT).contains("vmware")) return true;
        else if (hal.getComputerSystem().getManufacturer().toLowerCase(Locale.ROOT).contains("virtualbox")) return true;
        else return hal.getComputerSystem().getManufacturer().toLowerCase(Locale.ROOT).contains("hyper-v");
        // These are just my guesses, I'm going to verify these later
    }
}
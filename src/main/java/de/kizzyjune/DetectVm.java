package de.kizzyjune;

import oshi.SystemInfo;
import oshi.hardware.HardwareAbstractionLayer;

import java.util.Locale;

public final class DetectVm {
    public static boolean isVm() {
        final SystemInfo sysinf = new SystemInfo();
        final HardwareAbstractionLayer hal = sysinf.getHardware();
        if (hal.getComputerSystem().getManufacturer().toLowerCase(Locale.ROOT).contains("vmware")) return true; //if its vmware it shows vmware
        else if (hal.getComputerSystem().getManufacturer().toLowerCase(Locale.ROOT).contains("virtualbox")) return true; // if its virtual box it shows virtual box
        else return hal.getComputerSystem().getManufacturer().toLowerCase(Locale.ROOT).contains("hyper-v"); // if its hyper-v it shows hyper-v
        // These are just my guesses, I'm going to verify these later
    }
}
package de.kizzyjune;

import com.evilboi.fastjavafetch.collector.SystemCollector;
import oshi.SystemInfo;

import java.util.Locale;

public final class DetectVm {
    public static boolean isVm() {
        final String formattedHostModel = SystemCollector.formatHostModel(new SystemInfo().getHardware());
        if (formattedHostModel.toLowerCase(Locale.ROOT).contains("vmware")) return true;
        else if (formattedHostModel.toLowerCase(Locale.ROOT).contains("virtualbox")) return true;
        else if (formattedHostModel.toLowerCase(Locale.ROOT).contains("qemu")) return true;
        else return (formattedHostModel.toLowerCase(Locale.ROOT).contains("virtual machine"));
        // Yes, works for Windows Sandbox & Hyper-V, as they call themselves a 'Microsoft Corporation Virtual Machine'

    }
}
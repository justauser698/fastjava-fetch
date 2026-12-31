package com.evilboi.fastjavafetch.util;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import com.sun.jna.ptr.IntByReference;

/**
 * Best-effort helper to enable ANSI Virtual Terminal processing and UTF-8 output on Windows consoles.
 */
public final class WindowsConsole {
    private static final int STD_OUTPUT_HANDLE = -11;
    private static final int ENABLE_VIRTUAL_TERMINAL_PROCESSING = 0x0004;
    private static final int CP_UTF8 = 65001;
    private static final int BATTERY_FLAG_NO_SYSTEM_BATTERY = 0x80;

    private interface Kernel32 extends Library {
        Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class);

        Pointer GetStdHandle(int nStdHandle);

        boolean GetConsoleMode(Pointer hConsoleHandle, IntByReference lpMode);

        boolean SetConsoleMode(Pointer hConsoleHandle, int dwMode);

        boolean SetConsoleOutputCP(int wCodePageID);

        boolean GetSystemPowerStatus(byte[] lpSystemPowerStatus);
    }

    private WindowsConsole() {
    }

    public static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    /**
     * Enables ANSI escape sequences and UTF-8 output on Windows if running in a real console.
     * Safe no-op on Linux/macOS or when stdout is redirected.
     */
    public static void enableAnsiAndUtf8() {
        if (!isWindows()) {
            return;
        }
        try {
            final Kernel32 k32 = Kernel32.INSTANCE;
            k32.SetConsoleOutputCP(CP_UTF8);
            final Pointer out = k32.GetStdHandle(STD_OUTPUT_HANDLE);
            if (out == null || Pointer.nativeValue(out) == -1L || Pointer.nativeValue(out) == 0L) {
                return;
            }
            final IntByReference mode = new IntByReference();
            if (k32.GetConsoleMode(out, mode)) {
                final int newMode = mode.getValue() | ENABLE_VIRTUAL_TERMINAL_PROCESSING;
                k32.SetConsoleMode(out, newMode);
            }
        } catch (final Throwable ignored) {
            // Gracefully ignore when JNA or console handle is unavailable
        }
    }

    /**
     * Checks via Win32 {@code GetSystemPowerStatus} whether this Windows machine has a system battery.
     * Returns {@code true} on non-Windows platforms or if the status cannot be queried.
     */
    public static boolean hasSystemBattery() {
        if (!isWindows()) {
            return true;
        }
        try {
            final byte[] status = new byte[12];
            if (Kernel32.INSTANCE.GetSystemPowerStatus(status)) {
                final int batteryFlag = status[1] & 0xFF;
                return (batteryFlag & BATTERY_FLAG_NO_SYSTEM_BATTERY) == 0;
            }
        } catch (final Throwable ignored) {
        }
        return true;
    }

    /**
     * Reads a string value from {@code HKEY_LOCAL_MACHINE} without requiring WMI.
     * Returns an empty string on non-Windows platforms or if the key/value is missing or unreadable.
     */
    public static String readHklmString(final String keyPath, final String valueName) {
        if (!isWindows() || keyPath == null || valueName == null) {
            return "";
        }
        try {
            if (Advapi32Util.registryValueExists(WinReg.HKEY_LOCAL_MACHINE, keyPath, valueName)) {
                final String value = Advapi32Util.registryGetStringValue(WinReg.HKEY_LOCAL_MACHINE, keyPath, valueName);
                return value == null ? "" : value;
            }
        } catch (final Throwable ignored) {
        }
        return "";
    }
}

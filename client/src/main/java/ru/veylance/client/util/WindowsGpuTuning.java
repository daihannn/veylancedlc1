package ru.veylance.client.util;

import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WindowsGpuTuning {
    private static final Logger LOGGER;
    private static final int NORMAL_PRIORITY = 2;
    private static final int HIGH_PRIORITY = 4;
    private static final String GPU_PREFERENCES_KEY = "Software\\Microsoft\\DirectX\\UserGpuPreferences";
    private static final String GPU_PREFERENCE_NAME = "GpuPreference";
    private static final String HIGH_PERFORMANCE_VALUE = "2";

    private WindowsGpuTuning() {
    }

    public static boolean isAvailable() {
        return Platform.isWindows() && !Boolean.getBoolean("veylance.noGpuTuning");
    }

    public static String apply(boolean highPriority, boolean highPerformanceGpu) {
        if (!isAvailable()) {
            return "";
        }

        ArrayList obj = new ArrayList();
        if (setSchedulingPriority(highPriority ? 4 : 2) && highPriority) {
            obj.add("приоритет видеокарты");
        }

        if (setHighPerformancePreference(highPerformanceGpu) && highPerformanceGpu) {
            obj.add("мощная видеокарта со следующего запуска");
        }

        return String.join(" · ", obj);
    }

    public static void reset() {
        if (isAvailable()) {
            setSchedulingPriority(2);
            setHighPerformancePreference(false);
        }
    }

    private static boolean setSchedulingPriority(int priority) {
        try {
            Pointer obj = NativeLibrary.getInstance("kernel32").getFunction("GetCurrentProcess").invokePointer(new Object[0]);
            return NativeLibrary.getInstance("gdi32").getFunction("D3DKMTSetProcessSchedulingPriorityClass").invokeInt(new Object[]{obj, priority}) == 0;
        } catch (Throwable failure) {
            LOGGER.warn("GPU scheduling priority not changed", failure);
            return false;
        }
    }

    private static boolean setHighPerformancePreference(boolean enabled) {
        try {
            String obj = ProcessHandle.current().info().command().orElse(null);
            if (obj == null) {
                return false;
            }

            boolean obj2 = Advapi32Util.registryKeyExists(WinReg.HKEY_CURRENT_USER, "Software\\Microsoft\\DirectX\\UserGpuPreferences");
            String str = obj2 && Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, "Software\\Microsoft\\DirectX\\UserGpuPreferences", obj)
                ? Advapi32Util.registryGetStringValue(WinReg.HKEY_CURRENT_USER, "Software\\Microsoft\\DirectX\\UserGpuPreferences", obj)
                : "";
            ArrayList list = new ArrayList();
            String str2 = null;

            for (String str3 : str.split(";")) {
                if (!str3.isBlank()) {
                    if (str3.startsWith("GpuPreference=")) {
                        str2 = str3.substring("GpuPreference".length() + 1).trim();
                    } else {
                        list.add(str3);
                    }
                }
            }

            if (enabled) {
                if ("2".equals(str2)) {
                    return true;
                }

                list.add("GpuPreference=2");
            } else if (!"2".equals(str2)) {
                return true;
            }

            if (list.isEmpty()) {
                Advapi32Util.registryDeleteValue(WinReg.HKEY_CURRENT_USER, "Software\\Microsoft\\DirectX\\UserGpuPreferences", obj);
                return true;
            }

            if (!obj2) {
                Advapi32Util.registryCreateKey(WinReg.HKEY_CURRENT_USER, "Software\\Microsoft\\DirectX\\UserGpuPreferences");
            }

            Advapi32Util.registrySetStringValue(
                WinReg.HKEY_CURRENT_USER, "Software\\Microsoft\\DirectX\\UserGpuPreferences", obj, String.join(";", list) + ";"
            );
            return true;
        } catch (Throwable failure) {
            LOGGER.warn("Graphics preference not changed", failure);
            return false;
        }
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/gpu");
        LOGGER = logger;
    }
}

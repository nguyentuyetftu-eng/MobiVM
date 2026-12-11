package com.vectras.vm.manager;

import android.content.Context;

import com.vectras.qemu.MainSettingsManager;
import com.vectras.vm.settings.ItemSettingsSelector;
import com.vectras.vterm.Terminal2;

public class QemuManager {
    public static final int DEFAULT_REFRESH_RATE = 60;
    public static final int DEFAULT_LOW_REFRESH_RATE = 30;

    public static boolean isSupportSetRefreshRate(Context context) {
        return new Terminal2(context).executeOnThisThread(getQemuExecutableFile(context) + " -vnc help").contains("refresh-rate");
    }

    public static boolean isSupportAcpiTable(Context context) {
        String currentArch = MainSettingsManager.getArch(context);

        return currentArch.equals(MainSettingsManager.X86_64_ARCH) || currentArch.equals(MainSettingsManager.I386_ARCH);
    }

    public static int getAppropriateRefreshRate(Context context, String params, int max) {
        int result = DEFAULT_REFRESH_RATE;

        if (params.contains(" virio-vga") || params.contains(" virio-gpu")) result = max;

        if (params.contains("-vga vmware")
                || params.contains(" vmware-svga")
                || params.contains("-vga qxl")
                || params.contains(" qxl-vga")) result = 75;

        int refreshRateSetting = Integer.parseInt(ItemSettingsSelector.getVncRefreshRateValue(MainSettingsManager.getVncRefreshRate(context)));

        result = Math.min(result, refreshRateSetting);

        return result;
    }

    public static String getQemuExecutableFile(Context context) {
        return getQemuExecutableForArch(MainSettingsManager.getArch(context));
    }

    public static String getQemuExecutableForArch(String arch) {
        if (arch == null) return "qemu-system-x86_64";
        switch (arch) {
            case MainSettingsManager.I386_ARCH:
                return "qemu-system-i386";
            case MainSettingsManager.ARM64_ARCH:
                return "qemu-system-aarch64";
            case MainSettingsManager.PPC_ARCH:
                return "qemu-system-ppc";
            // Added by MobiVM (from Limbo).
            case MainSettingsManager.ARM_ARCH:
                return "qemu-system-arm";
            case MainSettingsManager.PPC64_ARCH:
                return "qemu-system-ppc64";
            case MainSettingsManager.SPARC_ARCH:
                return "qemu-system-sparc";
            case MainSettingsManager.SPARC64_ARCH:
                return "qemu-system-sparc64";
            default:
                return "qemu-system-x86_64";
        }
    }
}

package com.vectras.vm.creator.utils;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.vectras.qemu.MainSettingsManager;
import com.vectras.vm.R;
import com.vectras.vm.main.vms.DataMainRoms;

import java.util.ArrayList;
import java.util.List;

/**
 * MobiVM: one-tap Windows settings. Only settings are filled in; MobiVM doesn't ship or download
 * Windows. Where Microsoft still offers an official ISO, the template links to that page.
 * List positions below refer to ListManager (machines, CPUs, cores, graphics, network, sound, input).
 */
public final class WindowsTemplates {

    public static final class Template {
        public final @StringRes int name;
        public final @StringRes int note;
        public final @Nullable String officialIsoPage;
        final String[] archs;
        final int machine, cpu, cores, memory, graphics, network, sound, mouse, keyboard;
        final boolean uefi;
        final String extraParams;
        final String diskInterface;

        Template(int name, int note, String officialIsoPage, String[] archs, int machine, int cpu, int cores, int memory,
                 int graphics, int network, int sound, int mouse, int keyboard, boolean uefi, String extraParams, String diskInterface) {
            this.name = name;
            this.note = note;
            this.officialIsoPage = officialIsoPage;
            this.archs = archs;
            this.machine = machine;
            this.cpu = cpu;
            this.cores = cores;
            this.memory = memory;
            this.graphics = graphics;
            this.network = network;
            this.sound = sound;
            this.mouse = mouse;
            this.keyboard = keyboard;
            this.uefi = uefi;
            this.extraParams = extraParams;
            this.diskInterface = diskInterface;
        }

        boolean supports(String arch) {
            for (String a : archs) if (a.equals(arch)) return true;
            return false;
        }
    }

    private static final String[] PC_32_AND_64 = {MainSettingsManager.X86_64_ARCH, MainSettingsManager.I386_ARCH};
    private static final String[] PC_64 = {MainSettingsManager.X86_64_ARCH};
    private static final String[] ARM_64 = {MainSettingsManager.ARM64_ARCH};

    private static final String ARM_USB_INPUT =
            "-device qemu-xhci,id=mobivmusb -device usb-kbd,bus=mobivmusb.0 -device usb-tablet,bus=mobivmusb.0";

    // machine: 1 = pc (i440FX), 2 = q35 | cpu: 0 = default, 4 = max (x86), 1 = max (ARM64)
    // cores: 1 = 2 cores, 2 = 4 cores | graphics: 2 = VGA, 4 = Cirrus, 10 = ramfb
    // network: 1 = e1000e, 3 = e1000, 13 = rtl8139, 17 = virtio-net | sound: 0 = none, 2 = HD Audio, 6 = SB16
    // mouse: 2 = USB tablet | keyboard: 0 = PS/2
    private static final Template[] ALL = {
            new Template(R.string.win_xp, R.string.win_xp_note, null, PC_32_AND_64,
                    1, 0, 1, 512, 4, 13, 6, 2, 0, false, "", ""),
            new Template(R.string.win_7, R.string.win_7_note, null, PC_32_AND_64,
                    1, 0, 1, 2048, 2, 3, 2, 2, 0, false, "", ""),
            new Template(R.string.win_10, R.string.win_10_note, "https://www.microsoft.com/software-download/windows10", PC_64,
                    2, 4, 2, 3072, 2, 1, 2, 2, 0, false, "", ""),
            new Template(R.string.win_11, R.string.win_11_note, "https://www.microsoft.com/software-download/windows11", PC_64,
                    2, 4, 2, 4096, 2, 1, 2, 2, 0, true, "", ""),
            new Template(R.string.win_10_arm, R.string.win_arm_note, null, ARM_64,
                    0, 1, 2, 4096, 10, 17, 0, 0, 0, true, ARM_USB_INPUT, "nvme"),
            new Template(R.string.win_11_arm, R.string.win_arm_note, "https://www.microsoft.com/software-download/windows11arm64", ARM_64,
                    0, 1, 2, 4096, 10, 17, 0, 0, 0, true, ARM_USB_INPUT, "nvme"),
    };

    private WindowsTemplates() {
    }

    public static List<Template> forArch(String arch) {
        List<Template> list = new ArrayList<>();
        for (Template t : ALL) if (t.supports(arch)) list.add(t);
        return list;
    }

    /** Copies the template's settings into the VM. Disks, CDs and the VM's name are left alone. */
    public static void apply(Template t, DataMainRoms vm) {
        vm.machine = t.machine;
        vm.cpu = t.cpu;
        vm.cores = t.cores;
        vm.threads = 0;
        vm.memory = t.memory;
        vm.graphicCard = t.graphics;
        vm.networkCard = t.network;
        vm.soundCard = t.sound;
        vm.mouse = t.mouse;
        vm.keyboard = t.keyboard;
        vm.isUseDefaultBios = true;
        vm.isUseUefi = t.uefi;
        vm.isUseLocalTime = true; // Windows keeps the hardware clock in local time
        vm.nvirt = false;
        vm.diskInterface = t.diskInterface;
        if (!t.extraParams.isEmpty() && (vm.itemExtra == null || !vm.itemExtra.contains(t.extraParams))) {
            vm.itemExtra = (vm.itemExtra == null || vm.itemExtra.trim().isEmpty()) ? t.extraParams : vm.itemExtra.trim() + " " + t.extraParams;
        }
    }
}

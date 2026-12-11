package com.vectras.vm.manager;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.vectras.qemu.MainSettingsManager;
import com.vectras.vm.R;
import com.vectras.vm.utils.DialogUtils;
import com.vectras.vterm.Terminal2;

import java.io.File;

/**
 * MobiVM: installs the extra QEMU emulators (ARM 32-bit, PowerPC 64, SPARC, SPARC64)
 * that Limbo PC Emulator supported, from Alpine Linux packages inside the QEMU environment.
 */
public class ExtraArchInstaller {

    private static final String[] BINARIES = {
            "qemu-system-arm", "qemu-system-ppc64", "qemu-system-sparc", "qemu-system-sparc64"
    };

    private static final String PACKAGES = "qemu-system-arm qemu-system-ppc64 qemu-system-sparc qemu-system-sparc64 "
            + "qemu-ppc-firmware qemu-hw-display-virtio-gpu qemu-hw-display-virtio-gpu-pci";

    private static final String OK_MARKER = "MOBIVM_EXTRA_ARCH_42_OK";

    private ExtraArchInstaller() {
    }

    /** True if the QEMU program for this architecture is present in the environment. */
    public static boolean isBinaryInstalled(Activity activity, String arch) {
        String binary = QemuManager.getQemuExecutableForArch(arch);
        String distro = activity.getFilesDir().getAbsolutePath() + "/distro";
        return new File(distro + "/usr/bin/" + binary).exists()
                || new File(distro + "/usr/local/bin/" + binary).exists();
    }

    public static boolean isAllInstalled(Activity activity) {
        String distro = activity.getFilesDir().getAbsolutePath() + "/distro";
        for (String binary : BINARIES) {
            if (!new File(distro + "/usr/bin/" + binary).exists()
                    && !new File(distro + "/usr/local/bin/" + binary).exists()) return false;
        }
        return true;
    }

    private static boolean isEnvironmentReady(Activity activity) {
        String distro = activity.getFilesDir().getAbsolutePath() + "/distro";
        return new File(distro + "/sbin/apk").exists();
    }

    /**
     * Runs {@code onReady} right away for the original Vectras architectures or when the
     * emulator is already installed. Otherwise offers to install the extra emulators first.
     */
    public static void ensureInstalled(Activity activity, String arch, Runnable onReady) {
        if (!MainSettingsManager.isExtraArch(arch) || isBinaryInstalled(activity, arch)) {
            onReady.run();
            return;
        }

        if (!isEnvironmentReady(activity)) {
            DialogUtils.oopsDialog(activity, activity.getString(R.string.extra_arch_needs_setup));
            return;
        }

        DialogUtils.twoDialog(activity,
                activity.getString(R.string.extra_arch_install_title),
                activity.getString(R.string.extra_arch_install_content),
                activity.getString(R.string.extra_arch_install_button),
                activity.getString(R.string.cancel),
                true,
                R.drawable.round_file_download_24,
                true,
                () -> install(activity, onReady),
                null,
                null);
    }

    private static void install(Activity activity, Runnable onReady) {
        View progressView = LayoutInflater.from(activity).inflate(R.layout.dialog_progress_style, null);
        TextView progressText = progressView.findViewById(R.id.progress_text);
        progressText.setText(activity.getString(R.string.extra_arch_installing));
        AlertDialog progressDialog = new MaterialAlertDialogBuilder(activity, R.style.CenteredDialogTheme)
                .setView(progressView)
                .setCancelable(false)
                .create();
        progressDialog.show();

        StringBuilder check = new StringBuilder();
        for (String binary : BINARIES) check.append(binary).append(" --version >/dev/null && ");

        // The marker is computed by the shell, so it only appears in the log if every step succeeded.
        String command = "apk update && apk add " + PACKAGES + " && " + check + "echo MOBIVM_EXTRA_ARCH_$((40+2))_OK";

        Terminal2 terminal = new Terminal2(activity);
        terminal.execute(command, new Terminal2.Terminal2Callback() {
            @Override
            public void onRunning(String cmd, String newLine) {
                activity.runOnUiThread(() -> progressText.setText(
                        activity.getString(R.string.extra_arch_installing) + "\n" + newLine));
            }

            @Override
            public void onFinished(String cmd, String log, int status) {
                activity.runOnUiThread(() -> {
                    dismiss(progressDialog);
                    if (status == terminal.SUCCESS && log != null && log.contains(OK_MARKER)) {
                        DialogUtils.oneDialog(activity,
                                activity.getString(R.string.done),
                                activity.getString(R.string.extra_arch_install_done),
                                activity.getString(R.string.ok),
                                true,
                                R.drawable.check_24px,
                                true,
                                onReady,
                                null);
                    } else {
                        showFailure(activity, log);
                    }
                });
            }

            @Override
            public void onError(String cmd, Exception exception) {
                activity.runOnUiThread(() -> {
                    dismiss(progressDialog);
                    showFailure(activity, exception.getMessage());
                });
            }
        });
    }

    private static void dismiss(AlertDialog dialog) {
        try {
            if (dialog.isShowing()) dialog.dismiss();
        } catch (Exception ignored) {
        }
    }

    private static void showFailure(Activity activity, String log) {
        String tail = log == null ? "" : log.trim();
        if (tail.length() > 1500) tail = tail.substring(tail.length() - 1500);
        DialogUtils.oneDialog(activity,
                activity.getString(R.string.oops),
                activity.getString(R.string.extra_arch_install_failed) + (tail.isEmpty() ? "" : "\n\n" + tail),
                R.drawable.error_96px);
    }
}

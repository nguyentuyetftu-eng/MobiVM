# MobiVM

Run computer operating systems on your Android phone. MobiVM is a QEMU virtual machine app based on [Vectras VM](https://github.com/xoureldeen/Vectras-VM-Android), with the extra hardware options of [Limbo PC Emulator](https://github.com/limboemu/limbo) added on top.

[![License: GPL v2](https://img.shields.io/badge/License-GPL_v2-blue.svg)](LICENSE)

## Download

Get the latest APK from [Releases](https://github.com/nguyentuyetftu-eng/MobiVM/releases/latest).

| File | For |
| --- | --- |
| `MobiVM-arm64-v8a-*.apk` | Almost every phone from the last several years |
| `MobiVM-armeabi-v7a-*.apk` | Older 32-bit phones |
| `MobiVM-x86_64-*.apk`, `MobiVM-x86-*.apk` | Chromebooks and Android emulators |
| `MobiVM-universal-*.apk` | Any device (largest download) |

Android 6.0 or newer is required. A fast 64-bit phone with 8 GB of RAM is recommended.

## What it can run

| Architecture | Examples |
| --- | --- |
| x86-64 and i386 (PC) | Windows XP/7/10/11, Linux, ReactOS, FreeDOS, and **Android-x86 / Bliss OS** (a phone OS running on PC hardware) |
| ARM64 | Windows 10 and 11 on ARM, Linux for ARM, postmarketOS (a phone OS) |
| PowerPC | Mac OS 9, Mac OS X Tiger/Leopard |
| **ARM 32-bit** (from Limbo) | Raspberry Pi 2, Versatile and Express boards, generic ARM Linux |
| **PowerPC 64** (from Limbo) | IBM pSeries, Power Mac G5, PowerPC Linux and BSD |
| **SPARC / SPARC64** (from Limbo) | Sun SPARCstation and Ultra: old Solaris, NetBSD, OpenBSD, Linux |

**iOS is not supported.** QEMU can't run iOS on an Android phone. The research projects that boot old iOS versions in QEMU only run on desktop computers and need Apple firmware files.

Only download and run operating systems you're licensed to use. MobiVM doesn't include any operating system.

## Features

From Vectras VM:

- Create, edit, clone, import and export virtual machines (`.cvbi` packages)
- Machine, CPU, cores, memory, graphics card, network card, sound card, mouse and keyboard options
- Two hard disks, two CD-ROM drives, two floppy drives and a shared folder
- BIOS or UEFI firmware, boot order and boot menu
- Snapshots (save and restore a running machine)
- Change or eject CDs while the machine runs
- Built-in VNC display, external VNC, SPICE and X11 (Termux:X11) display modes, with 3dfx and GPU acceleration options
- ROM Store and Software Store, a terminal, a QEMU monitor, and disk image tools

Added in MobiVM (from Limbo PC Emulator):

- ARM 32-bit, PowerPC 64, SPARC and SPARC64 emulation. These emulators install on first use, about 20–40 MB.
- Linux kernel boot: kernel, initrd, kernel command line and device tree fields
- Port forwarding for the virtual network, for example `2222:22` to reach SSH inside the machine
- Hard disks 3 and 4
- Disable ACPI and disable HPET switches for PC machines
- English and Vietnamese app text, plus the other languages from Vectras VM

New in MobiVM:

- **Windows templates.** In the machine creator, tap **Windows template** and pick Windows XP, 7, 10 or 11 (x86-64), or Windows 10 or 11 on ARM (ARM64). MobiVM fills in machine settings that each version supports without extra drivers, such as the network card, sound card, firmware and disk type. The Windows 11 template also works for older Windows 11 versions such as 21H2.
- A new look: MobiVM's own blue-and-cyan colours, the Be Vietnam Pro font, a gradient home header, compact machine cards with a start button, and a new splash screen. To use your wallpaper's colours instead, turn on dynamic colour in **Settings → Theme**.

## How to use

1. Install the APK and open MobiVM. The first launch sets up QEMU and needs an internet connection.
2. Tap **+** and choose an architecture. For Windows or Android-x86, pick **x86-64**.
3. Give the machine a name, then choose a disk image or create a new one, and add an installation ISO as the CD-ROM.
4. Tap the machine to start it. The screen opens in the built-in VNC viewer.

### Installing Windows

MobiVM doesn't include or download Windows, and it doesn't support modified copies of Windows such as Tiny10 or Tiny11. Use an installation ISO and a licence you own.

1. Get the ISO. Microsoft offers [Windows 11](https://www.microsoft.com/software-download/windows11), [Windows 11 on ARM](https://www.microsoft.com/software-download/windows11arm64) and [Windows 10](https://www.microsoft.com/software-download/windows10). Microsoft no longer offers Windows XP, Windows 7 or a Windows 10 on ARM ISO, so use your own installation disc image for those.
2. Tap **+**, choose **x86-64** (or **ARM64** for Windows on ARM), then tap **Windows template** and pick your version.
3. Add the ISO as the CD-ROM and create or choose a disk of at least 32 GB (64 GB for Windows 11), then start the machine.

Things to know:

- Windows 10 and 11 are very slow when emulated on a phone; Windows XP and 7 are far more usable.
- Windows 11 setup checks for TPM 2.0 and Secure Boot, which this emulator doesn't provide. You may need to bypass those checks during setup.
- Windows on ARM has no built-in driver for the virtual network card. Add the Windows VirtIO Drivers ISO from the Software Store as a second CD-ROM and install the driver from `NetKVM\w11\ARM64`.

Tips:

- If a machine closes by itself ("signal 9") on Android 12 or later, Android is stopping background processes. On Android 14 and later, turn on **Developer options → Disable child process restrictions**. On Android 12–13, run `adb shell "/system/bin/device_config put activity_manager max_phantom_processes 2147483647"` from a computer.
- Machines run fastest with the 64-bit APK on a recent phone. Older operating systems run much better than new ones.
- To boot a Linux kernel directly, open **Firmware** in the machine's settings and fill in the kernel fields.
- On a Raspberry Pi or Versatile Express machine, the main disk is attached as the SD card.

## Build

Every push to `main` builds the APKs with GitHub Actions and publishes them as a release.

The build is signed with the key in two repository secrets (**Settings → Secrets and variables → Actions**):

- `MOBIVM_KEYSTORE_B64`: the base64 text of `mobivm.jks`
- `MOBIVM_KEYSTORE_PASSWORD`: its password

Without them, the workflow signs with a temporary key, and that APK can't be updated in place by a later build. Never commit the keystore to this repository.

The PRoot bootstrap archives in `app/src/main/assets/bootstrap/` come from Vectras VM and contain its app data path. `tools/patch-bootstrap.py` rewrites that path for MobiVM's app ID; run it again whenever you copy newer archives from upstream.

To build locally, use Android Studio with JDK 21, put `mobivm.jks` in the project root and set `MOBIVM_STORE_PASSWORD` and `MOBIVM_KEY_PASSWORD`, then run `./gradlew assembleRelease`.

## Online files

The app reads these files from this repository at runtime, so they can be changed without a new APK:

- `web/data/setupfiles.json`: where the QEMU environment is downloaded from (currently the Vectras VM project's public releases)
- `web/data/UpdateConfig.json`: the latest MobiVM version. Raise `versionCode` here after publishing a newer APK to show an update prompt.
- `web/data/vroms-store.json` and `web/data/software-store.json`: the ROM Store and Software Store lists

## License and credits

MobiVM is free software under the [GNU General Public License v2](LICENSE). It's a modified version of Vectras VM by xoureldeen, AnBui2004 and the Vectras contributors. If you share the APK, you must also make this source code available.

MobiVM also builds on the work of:

- [Vectras VM](https://github.com/xoureldeen/Vectras-VM-Android) (GPL-2.0)
- [Limbo PC Emulator](https://github.com/limboemu/limbo) (feature ideas, GPL-2.0)
- [QEMU](https://www.qemu.org/), [Alpine Linux](https://www.alpinelinux.org/), [PRoot](https://proot-me.github.io/), [Termux](https://github.com/termux)
- [QEMU 3dfx patches](https://github.com/kjliew/qemu-3dfx), [Mesa for Android Container](https://github.com/lfdevs/mesa-for-android-container)
- [Glide](https://github.com/bumptech/glide), [Gson](https://github.com/google/gson), [OkHttp](https://github.com/square/okhttp), [ZoomImageView](https://github.com/k1slay/ZoomImageView)
- [Be Vietnam Pro](https://github.com/bettergui/BeVietnamPro) font by Lâm Bảo, Tony Le and ViệtAnh Nguyễn (SIL Open Font License 1.1, included in `app/src/main/assets/licenses`)

Windows is a trademark of Microsoft Corporation. MobiVM isn't affiliated with or endorsed by Microsoft.

See also the [Terms of Service](TERMSOFSERVICE.md) and [Privacy Policy](PRIVACYANDPOLICY.md), which are also on the app's About screen.

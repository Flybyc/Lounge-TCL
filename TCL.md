# Lounge TCL 1.2.1-tcl.2

Lounge TCL 1.2.1-tcl.2 is based on [Lounge v1.2.1](https://github.com/Gingerbreadfork/lounge/releases/tag/v1.2.1). Tested on a TCL AFTDEC012E running Fire OS 8. The launcher requires 32-bit ARM support (`armeabi-v7a`).

## Downloads

| File | Purpose |
| --- | --- |
| [Lounge-TCL-1.2.1-tcl.2.apk](https://github.com/Flybyc/Lounge-TCL/releases/download/1.2.1-tcl.2/Lounge-TCL-1.2.1-tcl.2.apk) | Launcher with Fire TV settings, Wholphin integration and a backdrop gallery |
| [Retour-Lounge-TCL-1.0.apk](https://github.com/Flybyc/Lounge-TCL/releases/download/1.2.1-tcl.2/Retour-Lounge-TCL-1.0.apk) | Optional accessibility service that returns to Lounge when the Amazon home screen appears |

## Install or update

1. Download the APKs you want. Skip the source archives. On Fire TV, enable **ADB debugging** under **Settings → Device & Software → Developer Options**. If the menu is hidden, open **About** and press Select seven times on the device name.
2. Connect your computer and TV to the same network. Open a terminal in the download folder with Android SDK Platform-Tools on your PATH. Replace `TV_IP` with the TV’s IP address. Accept the authorization prompt on the TV.

```sh
adb connect TV_IP:5555
adb -s TV_IP:5555 install -r Lounge-TCL-1.2.1-tcl.2.apk
adb -s TV_IP:5555 shell am start -n tv.lounge.launcher.tcl/tv.lounge.launcher.MainActivity
```

3. If you already use Home on Fire, keep it enabled and select **Lounge TCL** as its target. Leave the Amazon launcher enabled. For the optional wake check, grant Lounge TCL usage access so it can recognize recent Amazon home transitions.

```sh
adb -s TV_IP:5555 shell cmd appops set tv.lounge.launcher.tcl GET_USAGE_STATS allow
```

4. To add **Retour Lounge TCL**, install the second APK and enable **Retour Lounge TCL** in the TV’s accessibility settings. It runs as a service and has no launcher icon. If Fire OS hides the switch, follow the [PowerShell instructions](https://github.com/Flybyc/Lounge-TCL/blob/1.2.1-tcl.2/TCL.md#enable-retour-lounge-tcl-with-powershell).

```sh
adb -s TV_IP:5555 install -r Retour-Lounge-TCL-1.0.apk
```

5. Press Home and test a sleep/wake cycle. To restart when Lounge’s internal ADB connection is unavailable, choose **Settings → This TV → Restart this TV**, then choose **Restart** in the Fire OS device panel and confirm.

An in-place update keeps data for an existing Lounge TCL installation signed with the same key. If Android reports a signature mismatch, stop and keep the installed app. Official Lounge uses a different package and stores its settings separately.

## Wholphin and wake behavior

Install Wholphin separately and sign in. In Lounge, configure **Settings → Plugins → Wholphin TCL** with your Jellyfin server. Automatic mode prefers Wholphin for opening titles. Jellyfin supplies the rows and artwork.

Retour Lounge TCL observes window changes without reading window contents or intercepting remote keys. Home on Fire can continue handling Home. Wake behavior depends on the firmware and whether Android permits background launches.

## Enable Retour Lounge TCL with PowerShell

Use this option only if the service switch is missing. Install the helper first. Replace `TV_IP` below and run the block in PowerShell after authorizing ADB. This appends the service to the current list, preserving Home on Fire and other enabled services.

```powershell
$tv = 'TV_IP:5555'
$service = 'local.tcl.retour/local.tcl.retour.Retour'
$installed = adb -s $tv shell pm path local.tcl.retour
if ($LASTEXITCODE -ne 0 -or $installed -notmatch '^package:') { throw 'Install Retour Lounge TCL first.' }
$current = adb -s $tv shell settings get secure enabled_accessibility_services
if ($LASTEXITCODE -ne 0 -or !$current) { throw 'Cannot read enabled services.' }
$services = @($current.Trim() -split ':' | Where-Object { $_ -and $_ -ne 'null' })
if ($service -notin $services -and 'local.tcl.retour/.Retour' -notin $services) {
    $services += $service
    adb -s $tv shell settings put secure enabled_accessibility_services ($services -join ':')
    if ($LASTEXITCODE -ne 0) { throw 'Fire OS rejected the change.' }
}
adb -s $tv shell settings put secure accessibility_enabled 1
adb -s $tv shell settings get secure enabled_accessibility_services
```

To turn the helper off, disable it under Accessibility or uninstall only `local.tcl.retour`. The helper prefers Lounge TCL and falls back to official Lounge if installed. Its [source](tools/RetourTCL) is separate from the launcher.

## TCL behavior

- The gallery starts after two idle minutes in Lounge and changes pictures every 30 seconds. The first key dismisses it. After another 28 minutes Lounge releases its keep-awake request. Fire OS controls physical sleep.
- The built-in wake check runs on the AFTDEC012E release build with Home on Fire or the configured Lounge Home service. It requires two observations of Amazon Home and makes at most two launch attempts within eight seconds. Recent usage events are processed in memory.
- The plugin keeps the identifier `local.tcl.wholphin` for existing rows and artwork. For direct links, enable automatic sign-in in Wholphin with a profile that requires no PIN.

## Build on Windows

Use a short checkout path. Install JDK 17 or 21, Android SDK platform and Build Tools 37, NDK 27.2.12479018, the MSVC C++ tools, CMake, Python 3, Git Bash, Node, pnpm 10 and stable Rust.

```powershell
rustup target add armv7-linux-androideabi wasm32-unknown-unknown
cargo install cargo-ndk --version 4.1.2
.\Build-TCL.ps1
```

The debug package installs alongside the release and disables automatic wake redirection. To sign your own release, set `lounge.storeFile`, `lounge.storePassword`, `lounge.keyAlias` and `lounge.keyPassword` in your user Gradle properties. Set `LOUNGE_PUBLISHER_KEY` to your private plugin signing key and run `.\Build-TCL.ps1 -Release`. Keep both signing keys private.

Use `.\Deploy-TCL.ps1 -Tv TV_IP:5555` to inspect a connected TV. Add `-Install` to update an existing signed installation or `-Debug -Install` to install the debug build.

## Verification

The release build passed native syscall and DEX register checks. The 43 Jellyfin plugin tests and the standalone Kotlin policy tests passed. The Fire OS restart panel was opened from Lounge TCL 1.2.1-tcl.2. The sleep/wake test was performed on 1.2.1-tcl.1.

# HMX Home — Phase 1 Foundation

Authorized Phase 1 implementation of the approved plan in [`plan.md`](plan.md).

Phase 1 delivers a real, installable launcher application with:

- `applicationId` `com.hmxos.home`, label **HMX Home**, `minSdk 26`, `targetSdk 35`
- a Compose placeholder home screen in the HMX visual identity
- HOME role qualification (`ACTION_MAIN` + `CATEGORY_DEFAULT` + `CATEGORY_HOME`)
- a safe `RoleManager` request flow with explicit user approval and post-result verification
- edge-to-edge layout, status/navigation/cutout inset handling
- JVM unit tests and a GitHub Actions workflow that produces a debug APK artifact

This phase intentionally does **not** include the full home UI, drawer, search, folders,
widgets, weather, settings, SystemUI replacement, or any network access.

## Build

Builds run in GitHub Actions cloud; no local Android SDK or Android Studio is required.

1. Push to the repository branch `phase1-foundation`.
2. The workflow `.github/workflows/android.yml` runs JVM unit tests and assembles the debug APK.
3. Download the `hmx-home-debug-apk` artifact from the workflow run page.

Toolchain: JDK 17, Gradle wrapper 8.13, Android Gradle Plugin 8.13.2, Kotlin 2.0.21,
Compose BOM 2025.06.00 (Compose 1.8.2).

## Manual OPPO A38 (CPH2579) verification

These steps require the physical device; they have **not** been executed by the build agent.

1. Download the `hmx-home-debug-apk` artifact and extract `app-debug.apk`.
2. Install it on the OPPO A38 (sideload, e.g. `adb install app-debug.apk`).
3. Open **HMX Home** from the app drawer.
4. Tap **Set HMX Home as default** and approve the system dialog.
5. In the Android/ColorOS default-home dialog, select **HMX Home**.
6. Confirm the status indicator reads **Default launcher · Active**.
7. Press the Home button or use the Home gesture; confirm HMX Home opens.
8. Open another application, then return Home; confirm HMX Home opens again.
9. Rotate the device and check that text is not hidden by the status bar, navigation bar or cutout.
10. Reboot the device and repeat steps 7–8 to verify default-launcher persistence.

If the device does not offer a HOME role dialog, choose HMX Home in **Settings → Default apps → Home**.
This OEM behavior is device-specific and remains **[Unverified]** until tested.

## Privacy and permissions

No runtime permissions, network access, analytics, telemetry, background service,
accessibility service, notification listener, overlay, root usage or SystemUI modification
are used in Phase 1. The only manifest visibility declaration is a `<queries>` entry for
launchable apps, needed by the future app drawer.

## Unverified items

- Actual Android version on the OPPO A38 (`adb shell getprop ro.build.version.release`).
- ColorOS HOME-role dialog, default-app settings path, gesture ownership and cutout behavior.
- On-device cold start, memory and stability. These are measured in Phase 8.

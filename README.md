# MS Battery Alert 🔋⚡

A lightweight native Android app (Kotlin, zero third-party dependencies) that shows a full-screen low-battery warning when your battery is at or below **20%** and not charging.

![MS Battery Alert](ms_battery_alert.png)

## Features

- **Real-time monitoring** of battery level, charging state and power connect/disconnect events.
- **Low battery overlay** shown on top of other apps at ≤ 20% while discharging.
- **Auto-dismiss** as soon as a charger is connected or the level rises above the threshold.
- **Foreground service** with an ongoing notification (tap to open the app).
- **Restarts after reboot / app update** if monitoring was enabled.
- Light and dark theme, edge-to-edge friendly UI.

## Structure

| File | Purpose |
|------|---------|
| `MainActivity.kt` | Dashboard: overlay permission, start/stop, live battery status |
| `BatteryOverlayService.kt` | Foreground service (`specialUse`), battery receiver, overlay window |
| `BatteryState.kt` | Pure battery logic (percentage, charging, `isLow`) – unit tested |
| `BootReceiver.kt` | Resumes monitoring after boot / update |
| `Prefs.kt` | "Monitoring enabled" flag |

## Permissions

- `SYSTEM_ALERT_WINDOW` – draw the warning over other apps
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` – background monitoring
- `POST_NOTIFICATIONS` – show the monitoring notification (Android 13+)
- `RECEIVE_BOOT_COMPLETED` – resume monitoring after reboot

## Build

Requirements: Android Studio (recent), Android SDK 36. Gradle auto-provisions the JDK 25 daemon toolchain (see `gradle/gradle-daemon-jvm.properties`); app code compiles to Java 17.

```bash
./gradlew assembleDebug      # debug APK
./gradlew testDebugUnitTest  # unit tests
```

`minSdk 28`, `targetSdk 36`. Release builds are signed with the keystore described in `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`; defaults to `release-key.jks` in the project root). Both files are git-ignored; without them `assembleRelease` produces an unsigned APK.

## License

MIT – see [LICENSE](LICENSE).

# AndroidAppLogs

A native Android application developed using clean Hexagonal Architecture that captures and persists logs from all installed applications on the device.

## Key Features
- **App List Page:** Displays all apps with dynamic search/filtering. Shows log count badges for each application.
- **Log Display Page:** View full log streams for a specific package, with clipboard copy features and log-level filtering (ALL, Verbose, Debug, Info, Warning, Error).
- **History Retention:** Automatically maintains a 30-day log history (default) and purges older logs.
- **Settings Menu:** Toggle between Live Logcat collection and Mock/Simulated logs, adjust retention periods, or clear the database.

---

## How it Works
The application leverages a foreground collection service (`LogCollectorService`) that runs in the background.
1. **Mock Mode (Default):** Periodically generates realistic simulated logs across 6 common Android apps. Safe for sandboxed environments.
2. **Live Mode:** Spawns a native shell process executing `logcat -v threadtime`. It dynamically maps incoming process PIDs to package names by querying `ActivityManager.getRunningAppProcesses()` every 10 seconds.

*Note: Live Mode requires the `android.permission.READ_LOGS` permission to read logs from other applications.*

---

## Installation & Launch
1. Copy the compiled APK to your Android device.
2. Install the APK (allow installation from unknown sources).
3. (Optional) For **Live Mode**, grant the `READ_LOGS` permission via ADB:
   ```bash
   adb shell pm grant com.androidapplogs android.permission.READ_LOGS
   ```
4. Open the application, go to **Settings**, and toggle **Mock Mode** off to start receiving live logs!

---

## How to Build & Compile
The project is optimized for building natively on both standard desktops and arm64/aarch64 environments (such as Termux/PRoot Ubuntu).

### Build Command:
```bash
./gradlew assembleDebug
```
The output APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Run Tests:
```bash
./gradlew test
```

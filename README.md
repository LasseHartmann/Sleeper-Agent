# Sleeper Agent

A lightweight, OLED-minimalist Wear OS + Android companion app (Kotlin, Jetpack Compose) that detects when you fall asleep on your watch and automatically pauses media playback on your phone.

## How It Works

Both `:mobile` and `:wear` share the exact same `applicationId` (`com.lassehartmann.sleeperagent`) and communicate exclusively over the **Wearable Data Layer API**:

| Module | Role | Key APIs |
|---|---|---|
| `:wear` | Monitors passive `UserActivityInfo` while armed and triggers a pause once on transitioning into `USER_ACTIVITY_ASLEEP`. Re-registers automatically after watch reboot if left armed. | `PassiveMonitoringClient`, `PassiveListenerService`, `WorkManager`, `NodeClient`, `MessageClient`, `DataClient` |
| `:mobile` | Listens for `/pause_music` and dispatches `KeyEvent.KEYCODE_MEDIA_PAUSE` (`ACTION_DOWN` + `ACTION_UP`) so already-paused playback never resumes. Syncs `/sleeper_state` and persists the last trigger timestamp locally. | `WearableListenerService`, `AudioManager.dispatchMediaKeyEvent`, Preferences DataStore |

- **No `INTERNET` permission** in either module. All state stays strictly on your watch and phone.
- **Play-safe battery settings:** Does not declare `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. Opens the standard system `Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` screen.
- **Non-standalone Wear app:** Declares `com.google.android.wearable.standalone = false`.

## Versioning Scheme (Google Play Multi-AAB)

Google Play shares one `versionCode` namespace across phone and Wear OS artifacts uploaded to the same listing. Both modules read semantic version values from `gradle.properties` and compute a distinct, strictly increasing `versionCode` below Play's `2,100,000,000` ceiling:

```text
versionCode = formFactor * 100_000_000 + major * 1_000_000 + minor * 10_000 + patch * 100 + build
```

- **`:mobile` (`formFactor = 1`):** `1.0.0` (build `1`) → `101000001` (`minSdk = 26`, `targetSdk = 36`)
- **`:wear` (`formFactor = 2`):** `1.0.0` (build `1`) → `201000001` (`minSdk = 30`, `targetSdk = 35`)

You can bump `sleeper.mobileVersionBuild` and `sleeper.wearVersionBuild` independently in `gradle.properties` or via `-P` flags when shipping a fix to only one form factor.

---

## Local Build & Testing

Requires JDK 17+ (tested with JDK 25 / Android Studio JBR), Android SDK (`compileSdk = 37.1`), and Gradle `9.4.1` (included via wrapper).

### Windows (PowerShell)

```powershell
# Build debug APKs for both modules
.\gradlew.bat :mobile:assembleDebug :wear:assembleDebug

# Run JVM unit tests
.\gradlew.bat :mobile:testDebugUnitTest :wear:testDebugUnitTest
```

### macOS / Linux

```bash
./gradlew :mobile:assembleDebug :wear:assembleDebug
./gradlew :mobile:testDebugUnitTest :wear:testDebugUnitTest
```

---

## Sideloading with `adb`

> **Important:** The Wearable Data Layer only delivers messages between apps with the **same package name and signing certificate**. Always install matching `debug` builds (built with the same debug keystore) or matching `release` builds on both devices.

1. List connected devices to find each serial:
   ```powershell
   adb devices -l
   ```

2. **(Optional) Connect a device over Wireless Debugging:**
   - Enable **Developer options → Wireless debugging** on the phone or watch.
   - If pairing for the first time, choose **Pair device with pairing code**:
     ```powershell
     adb pair <DEVICE_IP>:<PAIR_PORT>
     ```
   - Connect using the main IP address and port shown on the Wireless debugging screen:
     ```powershell
     adb connect <DEVICE_IP>:<DEBUG_PORT>
     ```

3. Install each APK to its target serial:
   ```powershell
   # Phone (Android companion)
   adb -s <PHONE_SERIAL> install -r mobile\build\outputs\apk\debug\mobile-debug.apk

   # Watch (Wear OS)
   adb -s <WATCH_SERIAL> install -r wear\build\outputs\apk\debug\wear-debug.apk
   ```

4. **Quick smoke test:**
   - Open **Sleeper Agent** on the phone and confirm **WEAR LINK** shows `LINKED`.
   - Start playback in Spotify (or another media app) on the phone.
   - Open **Sleeper Agent** on the watch, tap **TEST PAUSE**, and confirm playback pauses and **LAST TRIGGER** updates on the phone.
   - Tap **ARM**, accept the **Activity recognition** rationale/prompt, and confirm both devices show `ARMED`.

---

## Xiaomi HyperOS Background Setup

Xiaomi HyperOS aggressively restricts background apps overnight, which can prevent `WearableListenerService` from waking up when the watch sends `/pause_music`. Configure **Sleeper Agent** on your Xiaomi phone as follows:

1. **Unrestricted battery:** Open **Sleeper Agent** → tap **BATTERY SETTINGS** (or **Settings → Apps → Manage apps → Sleeper Agent → Battery**) → select **No restrictions**.
2. **Background autostart:** **Settings → Apps → Manage apps → Sleeper Agent → Background autostart** → **Enable**.
3. **Mi Fitness / Wear OS companion:** Ensure **Mi Fitness** (or the companion app managing your Xiaomi Watch 2) is also set to **No restrictions** and **Background autostart** so the Bluetooth Wearable Data Layer stays alive overnight.
4. **Pause app activity if unused:** Disable **Pause app activity if unused** in **App info → Sleeper Agent**.
5. *(Optional)* **Lock in Recents:** Open **Sleeper Agent**, swipe up into Recents, long-press the card, and tap the **lock** icon.

---

## Building Signed `.aab` Bundles for Google Play

Release builds enable R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) with ProGuard rules in `mobile/proguard-rules.pro` and `wear/proguard-rules.pro`.

### 1. Generate an upload keystore (once)

Store the keystore **outside** the repository (keystore extensions are also ignored by `.gitignore`):

```powershell
keytool -genkeypair -v `
  -keystore "$env:USERPROFILE\keystores\sleeper-agent-upload.jks" `
  -keyalg RSA -keysize 2048 -validity 10000 `
  -alias sleeper-agent
```

### 2. Provide signing credentials

Both modules read credentials from environment variables first, falling back to `local.properties` (never committed):

- `SLEEPER_KEYSTORE_PATH`
- `SLEEPER_KEYSTORE_PASSWORD`
- `SLEEPER_KEY_ALIAS`
- `SLEEPER_KEY_PASSWORD`

Example `local.properties` entries:

```properties
SLEEPER_KEYSTORE_PATH=C\:/Users/<you>/keystores/sleeper-agent-upload.jks
SLEEPER_KEYSTORE_PASSWORD=your-store-password
SLEEPER_KEY_ALIAS=sleeper-agent
SLEEPER_KEY_PASSWORD=your-key-password
```

*(If these are omitted, release builds still run R8 and emit **unsigned** artifacts rather than silently signing with the debug key.)*

### 3. Build both App Bundles

```powershell
.\gradlew.bat :mobile:bundleRelease :wear:bundleRelease
```

Outputs:
- `mobile\build\outputs\bundle\release\mobile-release.aab`
- `wear\build\outputs\bundle\release\wear-release.aab`

### 4. Upload to Google Play Console

1. In Play Console, enable the **Wear OS** form factor under **Setup → Advanced settings → Release types / Form factors**.
2. Opt into **Play App Signing** so Google signs both bundles with the same app signing key (required for the Wearable Data Layer to communicate between Play-installed copies).
3. Upload `mobile-release.aab` to your standard Android track and `wear-release.aab` to the dedicated **Wear OS** track.
4. Provide a hosted copy of [PRIVACY_POLICY.md](PRIVACY_POLICY.md) in **App content → Privacy policy**.

---

## Credits & Privacy

- Dot-matrix display typeface: **Doto** by Óliver Lalan, licensed under the SIL Open Font License 1.1 (see [licenses/DOTO_OFL.txt](licenses/DOTO_OFL.txt)).
- Privacy policy template: [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

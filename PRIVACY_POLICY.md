# Privacy Policy — Sleeper Agent

**Last updated:** December 16, 2026 *(Placeholder — update contact details and host this page at a public HTTPS URL before publishing to Google Play.)*

## Overview

**Sleeper Agent** (`com.lassehartmann.sleeperagent`) is a companion application for Wear OS and Android designed to pause local media playback when your watch detects that you have fallen asleep.

Your privacy is built into the architecture: **no personal, usage, or health data ever leaves your devices.**

## Data We Collect

**None.** Sleeper Agent:

- Does **not** request the `INTERNET` permission.
- Does **not** connect to any remote server or cloud service.
- Does **not** include analytics, advertising, or crash-reporting SDKs.
- Does **not** sell, share, or transfer any data to third parties.

## On-Device Processing

Sleeper Agent accesses the following information strictly on your paired devices:

1. **Activity / Sleep State (Wear OS — `ACTIVITY_RECOGNITION`):**
   Used solely through Android Jetpack Health Services (`PassiveMonitoringClient`) while you have explicitly tapped **ARM**. When the system reports a transition into sleep, the watch sends a local `/pause_music` signal directly to your paired phone via the Google Play Services Wearable Data Layer. Raw activity history is not logged, exported, or stored.
2. **Local App Preferences (Wear OS & Android):**
   Stores only minimal local state using Android DataStore—whether monitoring is currently armed, the last known sleep-transition flag (to avoid duplicate pauses), and the timestamp and type (`sleep` or `test`) of the most recent pause trigger.

## Data Retention & Deletion

All stored preferences reside solely in each app's private storage with Android cloud backup disabled (`android:allowBackup="false"`). You can erase all locally stored data at any time by clearing the app's storage in system settings or uninstalling Sleeper Agent from your watch and phone.

## Permissions

- **`ACTIVITY_RECOGNITION` (Wear OS):** Required to receive passive sleep-state updates from Health Services.
- **`RECEIVE_BOOT_COMPLETED` (Wear OS):** Used only to re-register passive sleep-state monitoring after a watch restart if you previously left it armed.

## Contact

If you have questions about this privacy policy, please contact:

- **Developer:** Lasse Hartmann
- **Email:** *(add your Play Console support email before publishing)*
- **Repository:** https://github.com/LasseHartmann/Sleeper-Agent

# Chess

Android wrapper for the Chess web application.

## Build

The GitHub Actions workflow builds a debug APK on every push to `main` and can also be started manually.

Download the APK from the **Android APK** workflow run under **Artifacts**.

## Requirements

- Android 6.0 (API 23) or newer
- Internet connection for chess rules module, matchmaking and WebRTC peer-to-peer games

The original HTML interface is bundled locally in the APK and opened through AndroidX WebKit's HTTPS asset origin. Network modules and peer-to-peer signaling still require internet access.

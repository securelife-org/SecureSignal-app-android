# Contributing to SecureSignal

Contributions, bug reports, and security audits are welcome!

## Prerequisites
- **JDK 21**
- **Android SDK** (configured via `local.properties` or `ANDROID_HOME`)

## Local Setup
1. Fork and clone the repository:
   ```bash
   git clone https://github.com/securelife-org/SecureSignal-app-android.git
   cd SecureSignal-app-android
   ```
2. Configure `local.properties` (gitignored) with your `sdk.dir` and optional release keystore credentials:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   STORE_FILE=/path/to/release.keystore
   STORE_PASSWORD=your_store_password
   KEY_ALIAS=securesignal
   KEY_PASSWORD=your_key_password
   ```
3. Build a debug or release APK:
   ```bash
   ./gradlew :Signal-Android:assemblePlayProdDebug --console=plain
   ./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
   ```

## Guidelines
- Keep **Signal Protocol** and wire-format compatibility intact with official Signal clients.
- Do not commit secrets, keystores, `.env` files, or personal infrastructure IPs/hostnames.
- Update `SecureSignalChangelog.kt` and `CHANGELOG.md` when adding user-facing features.
- Run relevant unit tests before opening a Pull Request.

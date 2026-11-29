<p align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" alt="SecureSignal" width="760" />
</p>

# SecureSignal

A hardened, de-bloated, iOS-inspired, multi-theme fork of **Signal-Android** (base **8.36.1**), built by **securelife-org** for maximum discretion, minimal APK footprint, and full compatibility with official Signal servers.

---

## Highlights

- **Package ID:** `org.thoughtcrime.securesms.securesignal`
- **Architecture:** `arm64-v8a` (64-bit ARM)
- **Languages:** English (`en`), French (`fr`), Arabic (`ar`)
- **APK Size:** ~77 MB (R8-minified, resource-shrunk, compressed native libraries, unused `libmobilecoin.so` excluded)
- **Backend Compatibility:** Official Signal servers (wire protocol, registration, calls, and FCM/WebSocket push preserved)

---

## Features

### 1. iOS-Inspired UI & 10-Theme System
- **Custom Branding:** Emerald Shield & Lock adaptive launcher icon, matching splash screen, monochrome status-bar notification icon, and custom onboarding welcome screen.
- **Always-On iOS Design System:** Clean iOS grouped sections, toggle switches, chevrons, centered `MainToolbar` with inline Search pill, hairline navigation bar, `0.5dp` avatar-inset chat dividers, `#1C1C1E` incoming bubbles, capsule composer, and horizontal Cupertino slide transitions.
- **10 Themes (9 Curated + Custom Hex `#RRGGBB`)** *(Settings → Appearance → Color theme)*:
  1. **Stealth Emerald** *(default)*
  2. **Midnight Cyan**
  3. **Tactical Amber**
  4. **Crimson Ops**
  5. **Monochrome Ghost**
  6. **Nord Frost**
  7. **Dracula**
  8. **Catppuccin Mocha**
  9. **Material You** *(Android 12+)*
  10. **Custom** *(any `#RRGGBB` accent hex)*
- **Orthogonal True OLED Pitch Black:** Forces `#000000` dark surfaces and backgrounds while keeping your selected theme's accent and bubble colors.
- **Live Mini-Chat Preview & Styling:** Real-time preview in **Settings → Appearance**, live font size slider (`12sp`–`24sp`), font family (*System*, *Clean Sans*, *Monospace*, *Serif*), outgoing bubble fill (*Solid*, *Soft Tinted*, *Outlined*), avatar shape (*Circle*, *Rounded Square*, *Sharp Square*), bubble corners (*Sharp*, *Rounded*, *Pill*), and wallpaper dim slider (`0%`–`85%`).

### 2. Stealth, Privacy & Anti-Forensics
- **Hardened Fresh-Install Defaults:**
  - **Dark Theme** + **True OLED Pitch Black** enabled by default
  - **Screen Security** (blocks screenshots and recent-apps preview) **ON**
  - **Incognito Keyboard** **ON**
  - **Link Previews** **OFF**
  - **Disappearing Messages:** Strictly **12 hours** by default (no *Off* or `> 12h` options; incoming timers clamped to `<= 12h` locally)
  - **Phone Number Sharing:** Hidden (**Nobody**) by default
  - **Auto-Download Media:** Disabled (**OFF**) on Mobile, Wi-Fi, and Roaming by default
  - **Direct Share Shortcuts:** Disabled so recent contacts never leak to the Android Share sheet
- **Camouflage App Icons:** Disguise the launcher icon and app name as *Calculator*, *Clock*, or *Calendar*.
- **Disguised Notification Content:** Replace notification previews with customizable text or 1-tap presets (*System Sync*, *Calendar Reminder*, *Battery Saver*).
- **Hidden Chats:** Lock and hide selected conversations from the main chat list, unread badges, and notifications behind biometric/PIN authentication on every entry path (including long-pressing the toolbar title).
- **Granular Inactivity Lock Timeout:** Includes *Immediately*, *15 seconds*, and *30 seconds* screen-lock options.
- **Panic Lock / Quick Lock:** Toolbar lock action clears all active notifications and locks the app immediately.
- **Duress Wipe PIN:** Optional 4–12 digit secondary PIN in **Settings → Privacy → Stealth & anti-forensics**. Entering it on unlock silently wipes local databases, media, and preferences, then exits.
- **Always-On Background Delivery:** Restored `ForegroundService` (`remoteMessaging`, `IMPORTANCE_MIN`) + `BootReceiver` + battery-optimization exemption prompt so messages and calls arrive reliably while using other apps.

### 3. Calls, Screen Share & Media
- **Smooth Screen Sharing & High-Quality Video:** `1280px @ 24fps` screen share capturer and `CallDataMode.HIGH_ON_WIFI` with `20fps` minimum capture on Wi-Fi.
- **In-Call Network Stats HUD:** Live overlay showing connection adapter (Wi-Fi / Cellular / Ethernet / VPN), Direct P2P vs. Relayed status, and bandwidth alerts.
- **Call Preferences** *(Settings → Privacy → Call preferences)*:
  - Default self-view PiP corner & remember last dragged position
  - Mirror front camera, keep camera on when screen is off, hide self-view preview, double-tap PiP to flip camera
  - Screen-share framing (*Fit* vs. *Fill*), proximity sensor behavior, custom call disconnect tone
  - Auto-decline unknown / non-contact callers & live E2EE / Verified contact badge
- **Larger Emojis & Video PiP:** Larger jumbo (`1.15x`) & reaction emojis (`21dp` pill / `38dp` picker), automatic Picture-in-Picture on leaving video playback, local media cache cleaner, and `90–95` JPEG quality.

### 4. Stripped / Disabled Upstream Features
- **Removed / Hardened:** Stories, MobileCoin Payments (`libmobilecoin.so` excluded + incoming/sync payment handlers short-circuited against crash-loops), Donations / Badges / Google Play Billing, Paid Signal Cloud Backups / Archive UI, Megaphones, Call Quality Surveys, Vibration/Haptics, and remote `debuglogs.org` uploads.

---

## Building from Source

### Prerequisites
- **JDK 21**
- **Android SDK** (configured in `local.properties`)

### Release Signing (`local.properties`, gitignored)
```properties
sdk.dir=/path/to/Android/Sdk
STORE_FILE=/path/to/securesignal-release.keystore
STORE_PASSWORD=your_store_password
KEY_ALIAS=securesignal
KEY_PASSWORD=your_key_password
```

### Build Production APK
```bash
./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
```

Output:
```text
app/build/outputs/apk/playProd/release/SecureSignal-<version>-arm64-v8a.apk
```

---

## Hybrid In-App Auto-Updater
- **Private Repo Guarantee:** No GitHub URL, username, or org name exists anywhere inside the APK.
- **Architecture:** `latest.json` served via Tailscale Funnel (`https://homelab-1.tailefcb89.ts.net:10000/updates/latest.json`) backed by Proxmox LXC 116, paired with Cloudflare R2 CDN for fast APK downloads.
- **In-App UX:** Silent background pre-download with SHA-256 verification, floating iOS progress banner pill, live status in **Settings → Help/About**, silent shade progress notification, seamless `PackageInstaller` (`USER_ACTION_NOT_REQUIRED` on Android 12+), auto-relaunch, and post-update *"What's new"* dialog.
- **2-Step Play Protect Staging:**
  ```bash
  ./scripts/publish_update.sh --stage                       # bump + build + upload APK to R2
  ./scripts/publish_update.sh --promote --note "Changelog"  # publish latest.json in <1s
  ```

---

## Installing & Upgrading
- Download the latest `SecureSignal-<version>-arm64-v8a.apk` from [Releases](https://github.com/securelife-org/SecureSignal-app-android/releases) (or the public R2 release link) and install, or run:
  ```bash
  adb install -r SecureSignal-<version>-arm64-v8a.apk
  ```
- **Keep the same keystore:** Every release signed with the same keystore upgrades **in-place**, preserving all chats, keys, and settings.

---

## Syncing with Official Signal Updates

The `upstream` remote tracks `https://github.com/signalapp/Signal-Android.git`. When a new official Signal release tag is available:

```bash
git fetch upstream --tags
git checkout -b update/8.x.y
git diff v8.36.1..v8.x.y | git apply --3way
```

---

## License

Based on [Signal-Android](https://github.com/signalapp/Signal-Android), licensed under **AGPL-3.0-only**. See [LICENSE](LICENSE) for details.

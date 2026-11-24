# SecureSignal

A hardened, de-bloated, multi-theme fork of **Signal-Android** (base **8.36.1**), built for maximum discretion, minimal APK footprint, and full compatibility with official Signal servers.

---

## Highlights

- **Package ID:** `org.thoughtcrime.securesms.securesignal`
- **Architecture:** `arm64-v8a` (64-bit ARM)
- **Languages:** English (`en`), French (`fr`), Arabic (`ar`)
- **APK Size:** ~78 MB (R8-minified, resource-shrunk, compressed native libraries, unused `libmobilecoin.so` excluded)
- **Backend Compatibility:** Official Signal servers (wire protocol, registration, calls, and FCM/WebSocket push preserved)

---

## Features

### 1. Visual Identity & 9-Theme System
- **Custom Branding:** Emerald Shield & Lock adaptive launcher icon, matching splash screen, monochrome status-bar notification icon, and custom onboarding welcome screen.
- **10 Themes (9 Curated + Custom Hex `#RRGGBB`)** *(Settings → Appearance → Color theme)* with a horizontal visual swatch preview picker:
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
- **Full App Sync:** Themes apply across Compose screens, legacy XML views/dialogs, and default outgoing chat bubbles (while preserving any per-chat custom colors).

### 2. Stealth, Privacy & Anti-Forensics
- **Hardened Fresh-Install Defaults:**
  - **Dark Theme** + **True OLED Pitch Black** enabled by default
  - **Screen Security** (blocks screenshots and recent-apps preview) **ON**
  - **Incognito Keyboard** **ON**
  - **Link Previews** **OFF**
  - **Disappearing Messages:** Strictly **12 hours** by default (no *Off* or `> 12h` options; incoming longer/off timers clamped to 12h locally)
  - **Phone Number Sharing:** Hidden (**Nobody**) by default
  - **Auto-Download Media:** Disabled (**OFF**) on Mobile, Wi-Fi, and Roaming by default
  - **Direct Share Shortcuts:** Disabled so recent contacts never leak to the Android Share sheet
- **Camouflage App Icons:** Disguise the launcher icon and app name as *Calculator*, *Clock*, or *Calendar*.
- **Disguised Notification Content:** Replace notification previews with customizable text (defaults to *"System Sync"* / *"Background sync completed"*).
- **Hidden Chats:** Lock and hide selected conversations from the main chat list, unread badges, and notifications behind biometric/device authentication.
- **Granular Inactivity Lock Timeout:** Includes *Immediately*, *15 seconds*, and *30 seconds* screen-lock options.
- **Panic Lock / Quick Lock:** Toolbar lock action clears all active notifications and locks the app immediately.
- **Duress Wipe PIN:** Optional 4–12 digit secondary PIN in **Settings → Privacy → Stealth & anti-forensics**. Entering it on unlock silently wipes local databases, media, and preferences, then exits.
- **Live Mini-Chat Preview Card:** Real-time preview at the top of **Settings → Appearance** reflecting theme, OLED mode, bubble corners/fill, font size/family, and avatar shape.
- **Typography & Bubble Styling:** Live font size slider (`12sp`–`24sp`), app font family (*System*, *Clean Sans*, *Monospace*, *Serif*), outgoing bubble fill style (*Solid*, *Soft Tinted*, *Outlined*), chat avatar shape (*Circle*, *Rounded Square*, *Sharp Square*), and dark mode wallpaper dim slider (`0%`–`85%`).
- **Native Gestures & Comfort:** Disabled chat list swipe gestures to prevent accidental archiving, secret long-press on the *"SecureSignal"* toolbar title to jump to Hidden Chats, customizable double-tap message action (*Edit*, *Quick React ❤️*, *Quick Reply*, *Copy Text*, *Off*), and High sent media quality by default.
- **Message Bubble Corners & Compact Chat List:** Choose *Sharp (6dp)*, *Rounded (18dp)*, or *Pill (24dp)* bubbles, and toggle compact chat list spacing.
- **Disguised Notification Presets:** 1-tap toggle and quick presets (*System Sync*, *Calendar Reminder*, *Battery Saver*).
- **Sender Name Display Format:** Choose between Signal default, first name only, username first, first name + last initial, or system contact name first.

### 3. Calls & Media
- **In-Call Network Stats HUD:** Live overlay showing connection adapter (Wi-Fi / Cellular / Ethernet / VPN), Direct P2P vs. Relayed status, and bandwidth alerts.
- **Call Preferences** *(Settings → Privacy → Call preferences)*:
  - Default self-view PiP corner & remember last dragged position
  - Mirror front camera toggle
  - Keep camera on when screen is off
  - Screen-share framing (*Fit* vs. *Fill*)
  - Proximity sensor behavior (*Standard*, *Delayed 1.5s*, *Disabled*)
  - Custom call disconnect tone with preview
  - Hide self-view preview toggle (in-call menu & Call preferences)
  - Double-tap floating self-view PiP to flip camera
  - Auto-decline unknown / non-contact callers
  - Live E2EE / Verified contact status badge on the call screen
- **Video PiP Auto-Trigger:** Automatically shrink playing videos into Picture-in-Picture when leaving the media viewer.
- **Local Media Cache Cleaner:** Inspect and clear temporary media caches in **Manage Storage** without deleting messages or saved attachments.
- **Media Quality:** Audio remuxing enabled and higher JPEG compression quality (`90–95`) with standard `100 MiB` server-compatible attachment limits.

### 4. Stripped / Disabled Upstream Features
- **Removed / Disabled:** Stories, MobileCoin Payments (`libmobilecoin.so` excluded), Donations / Badges / Google Play Billing, Paid Signal Cloud Backups / Archive UI (local encrypted backups & Wi-Fi device transfer preserved), Megaphones & Call Quality Surveys, and remote `debuglogs.org` uploads (debug logs are local-only).

---

## Building from Source

### Prerequisites
- **JDK 21**
- **Android SDK** (configured in `local.properties`)

### Release Signing (`local.properties`, gitignored)
Create or update `local.properties` in the project root:

```properties
sdk.dir=/path/to/Android/Sdk
STORE_FILE=/path/to/securesignal-release.keystore
STORE_PASSWORD=your_store_password
KEY_ALIAS=securesignal
KEY_PASSWORD=your_key_password
```

*(Environment variables `STORE_FILE`, `STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` are also supported.)*

### Build Production APK
```bash
./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
```

Output:
```text
app/build/outputs/apk/playProd/release/SecureSignal-<version>-arm64-v8a.apk
```

---

## Self-Hosted In-App Auto-Updater
- **Private Repo Guarantee:** No GitHub URL, username, or repo name exists anywhere inside the APK.
- **Public Endpoint:** Served via Tailscale Funnel on port `10000` (`https://homelab-1.tailefcb89.ts.net:10000/updates/`) backed by Proxmox LXC 116 (`updates-cdn`, Nginx, `autoindex off`).
- **In-App Behavior:** Mandatory update prompt on startup when a newer `versionCode` is published (fails open if offline), plus manual **Check for updates** in **Settings → Help/About**. Downloads `release.apk`, verifies SHA-256 against `latest.json`, and launches Android's package installer.
- **1-Command Publish:**
  ```bash
  ./scripts/publish_update.sh --bump --build  # bump versionCode + build + atomic upload + verify
  ./scripts/publish_update.sh --build         # build + atomic upload + live HTTPS verify
  ./scripts/publish_update.sh           # upload existing release build
  ```

## Installing & Upgrading
- Download the latest `SecureSignal-<version>-arm64-v8a.apk` from [Releases](https://github.com/Azeddine-ta/SecureSignal/releases) and install, or run:
  ```bash
  adb install -r SecureSignal-<version>-arm64-v8a.apk
  ```
- **Keep the same keystore:** Every release signed with the same keystore upgrades **in-place**, preserving all chats, keys, and settings. Back up your keystore and passwords securely.

---

## Syncing with Official Signal Updates

The `upstream` remote tracks `https://github.com/signalapp/Signal-Android.git`. When a new official Signal release tag is available (e.g. `v8.37.0`):

```bash
git fetch upstream --tags
git checkout -b update/8.37.0
git diff v8.36.1..v8.37.0 | git apply --3way
```

Resolve any conflicts, rebuild with `./gradlew :Signal-Android:assemblePlayProdRelease --console=plain`, test on device, merge into `main`, push, and publish a new GitHub Release.

---

## License

Based on [Signal-Android](https://github.com/signalapp/Signal-Android), licensed under **AGPL-3.0-only**. See [LICENSE](LICENSE) for details.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" alt="SecureSignal" width="800" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Base-Signal%208.36.1-3A76F0?style=flat-square" alt="Base Signal 8.36.1" />
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-00E676?style=flat-square" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/ABI-arm64--v8a-1C1C1E?style=flat-square" alt="arm64-v8a" />
  <img src="https://img.shields.io/badge/License-AGPL--3.0--only-blue?style=flat-square" alt="AGPL-3.0-only" />
</p>

# SecureSignal

A hardened, de-bloated, iOS-inspired, multi-theme privacy fork of **Signal-Android** (`8.36.1`), maintained by **securelife-org** for maximum discretion, crisp UX, and 100% end-to-end encryption compatibility with official Signal servers.

---

## Highlights

- **Package ID:** `org.thoughtcrime.securesms.securesignal`
- **Architecture:** `arm64-v8a` (64-bit ARM)
- **Languages:** English (`en`), French (`fr`), Arabic (`ar`)
- **Backend Compatibility:** Official Signal servers (Signal Protocol, PQXDH, Sealed Sender, RingRTC calls, and WebSocket/FCM push preserved)

---

## Features Beyond Official Signal

### Stealth, Privacy & Anti-Forensics
- **Hardened Fresh-Install Defaults:** Dark Mode + True OLED Pitch Black (`#000000`), Screen Security ON, Incognito Keyboard ON, Link Previews OFF, Phone Number Sharing set to Nobody, Auto-Download OFF for photos/videos/docs (while stickers & emoji assets still work seamlessly), and Vibration/Haptics completely removed.
- **Strict 12-Hour Disappearing Messages:** Locked to **12 hours** across all chats, Storage Sync, and Backup Restore.
- **Native Burn-After-Reading (`10s / 30s / 60s`):** Long-press the Send button to send self-destructing messages that expire seconds after delivery without altering the chat's 12-hour timer.
- **Hidden Chats:** Hide conversations from the main list, unread counts, and notifications behind biometric/PIN authentication on every entry path (including long-pressing the toolbar title).
- **Duress Wipe PIN & Panic Lock:** Optional secondary unlock PIN that stops background services, wipes local databases/media/preferences, and exits; plus a 1-tap Panic Lock toolbar action.
- **Camouflage App Icons & Disguised Notifications:** Disguise the launcher icon/name (*Calculator*, *Clock*, *Calendar*) and replace notification previews with discreet presets (*System Sync*, *Calendar Reminder*, *Battery Saver*).

### iOS-Inspired Design, Themes & Messaging
- **Always-On iOS Design System:** Grouped cards, toggles, chevrons, centered toolbar with inline Search pill, hairline dividers, `#1C1C1E` incoming bubbles, capsule composer, and horizontal Cupertino slide transitions.
- **10 Themes + True OLED Pitch Black:** *Stealth Emerald*, *Midnight Cyan*, *Tactical Amber*, *Crimson Ops*, *Monochrome Ghost*, *Nord Frost*, *Dracula*, *Catppuccin Mocha*, *Material You*, and *Custom `#RRGGBB`*.
- **Deep Visual Controls:** Live Mini-Chat preview, font size/family, outgoing bubble fill (*Solid*, *Soft Tinted*, *Outlined*), avatar shape (*Circle*, *Squircle*, *Square*), bubble corners, and wallpaper dim slider.
- **100% On-Device Message Translation:** Long-press any message → **Translate** (powered offline by ML Kit after a one-time language pack download; zero message text sent to external translation APIs).

### Calls, Screen Share & Linked Devices
- **Interactive In-Call PiP Controls:** Mute, Speaker, and End Call buttons directly on the floating Picture-in-Picture window.
- **HD Video & Smooth Screen Share:** `1280px @ 24fps` screen sharing and high-quality Wi-Fi camera video (`CallDataMode.HIGH_ON_WIFI`).
- **In-Call Network HUD & Call Preferences:** Live P2P/Relay/Adapter overlay, auto-decline unknown callers, hide self-view, double-tap PiP camera flip, and automatic video PiP.
- **Background-Safe Linked Devices History Transfer:** *"Keep texting"* option with live background progress notification and guaranteed temporary archive cleanup.

### Reliability, Diagnostics & De-Bloating
- **24/7 Background Delivery:** `ForegroundService` (`remoteMessaging`, `IMPORTANCE_MIN`) + `BootReceiver` + battery optimization prompt.
- **Built-In Diagnostics & What's New:** **Settings → Help** includes **What's new in SecureSignal**, **Local Debug Report** (Copy/Share, never uploaded), and Signal's full **Debug log** viewer.
- **De-Bloated:** Stories, MobileCoin Payments (`libmobilecoin.so` excluded + hardened against payment crash-loops), Donations/Badges/Play Billing, Paid Cloud Backups UI, Megaphones, and Call Quality Surveys removed.

---

## Installing & Verifying Releases

1. Download the latest `SecureSignal-8.36.1-*.apk` from [**Releases**](https://github.com/securelife-org/SecureSignal-app-android/releases).
2. *(Optional)* Verify the signing certificate fingerprint:
   ```bash
   apksigner verify --print-certs SecureSignal-*.apk
   ```
   Expected **SHA-256**:
   ```text
   E4:8D:0F:50:A9:B4:42:75:58:96:1D:37:7E:03:60:8D:9B:C7:E0:31:82:B4:BD:BA:48:BE:A8:AF:E2:A9:EB:6B
   ```
3. Install on Android 8.0+ (`arm64-v8a`). All releases signed with the same key upgrade **in-place**, preserving chats and keys.

---

## Building from Source

See [CONTRIBUTING.md](CONTRIBUTING.md) for prerequisites, `local.properties` signing setup, and Gradle commands:

```bash
./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
```

Output APK:
```text
app/build/outputs/apk/playProd/release/SecureSignal-<version>-arm64-v8a.apk
```

### Optional Self-Hosted OTA Publishing
`scripts/publish_update.sh` supports 2-step `--stage` / `--promote` publishing using your own manifest host and S3/R2 storage configured via `~/.config/securesignal-publish.env` and `~/.config/securesignal-r2.env` (both outside git).

---

## License & Security

- Based on [Signal-Android](https://github.com/signalapp/Signal-Android), licensed under **AGPL-3.0-only**. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
- See [SECURITY.md](SECURITY.md) for vulnerability reporting and APK verification details.
- See [CHANGELOG.md](CHANGELOG.md) for full release history.

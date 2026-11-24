# SecureSignal

A hardened, de-bloated, privacy-focused custom build of **Signal-Android** (currently based on **8.36.1**), fully compatible with official Signal servers and future upstream Signal updates.

---

## Key Features & Customizations

### Visual Identity & Defaults
- **9 Full-Palette Themes + Visual Swatch Picker:** Choose between *Stealth Emerald*, *Midnight Cyan*, *Tactical Amber*, *Crimson Ops*, *Monochrome Ghost*, *Nord Frost*, *Dracula*, *Catppuccin Mocha*, and *Material You* (Android 12+), synced across Compose screens, legacy XML views, and default outgoing chat bubbles. Custom geometric shield & lock adaptive launcher icon, matching splash screen, and monochrome status-bar notification icon.
- **Hardened Fresh-Install Defaults:**
  - **Dark Theme** + **True OLED Pitch Black** (`#000000`) enabled by default
  - **Screen Security** (block screenshots & recent-apps preview) **ON**
  - **Incognito Keyboard** **ON**
  - **Link Previews** **OFF**
- **Trimmed Locales:** Built with `en`, `fr`, and `ar` resources (`arm64-v8a` only) for a smaller, cleaner APK.

### Stealth, Privacy & Anti-Forensics
- **Camouflage App Icons:** Disguise the launcher icon and label as *Calculator*, *Clock*, or *Calendar*.
- **Disguised Notification Content:** Replace notification text with customizable disguised titles/bodies (default: *"System Sync"*).
- **Hidden Chats:** Hide selected conversations from the main list, unread badges, and notifications behind biometric/device lock.
- **Granular Inactivity Screen Lock:** Includes *Immediately*, *15 seconds*, and *30 seconds* lock timeouts.
- **Panic Lock / Quick Lock:** Toolbar lock action clears all active notifications and immediately locks the app.
- **Duress Wipe PIN:** Optional secondary PIN in **Settings → Privacy**; entering it on unlock silently wipes local databases, media, and preferences, then exits.
- **Local Anti-Delete:** Optional toggle in **Settings → Privacy** to preserve incoming messages even if the sender triggers a remote delete.
- **Sender Name Display Format:** Customize how sender names appear in chats.

### Calls & Media
- **Call Preferences & In-Call Network Stats HUD:** View connection type (Wi-Fi/Cellular/VPN), Direct vs. Relayed mode, and bandwidth status; configure default self-view PiP corner, remember dragged position, mirror front camera, keep camera on when screen is off, screen-share Fit/Fill framing, proximity sensor behavior, and custom call disconnect tones.
- **Video PiP Auto-Trigger:** Automatically shrink playing videos into Picture-in-Picture when leaving the viewer.
- **Local Media Cache Cleaner:** Clear temporary thumbnails/caches in **Manage Storage** without deleting messages or saved attachments.

### Stripped / Disabled Upstream Features
- **Removed:** Stories, MobileCoin Payments, Donations / Badges / Google Play Billing, Paid Signal Cloud Backups / Archive UI (local encrypted backups are preserved), Megaphones & Surveys, and remote `debuglogs.org` uploads (debug logs remain local-only).

---

## Building for Production

### Prerequisites
- JDK 21
- Android SDK (configured in `local.properties` via `sdk.dir=...`)

### Release Signing (`local.properties`, gitignored)
Add your release keystore credentials to `local.properties` (or export them as environment variables):

```properties
sdk.dir=/path/to/Android/Sdk
STORE_FILE=/path/to/securesignal-release.keystore
STORE_PASSWORD=your_store_password
KEY_ALIAS=securesignal
KEY_PASSWORD=your_key_password
```

### Build Command
```bash
./gradlew :Signal-Android:assemblePlayProdRelease --console=plain
```

Output APK (`arm64-v8a`, R8-minified, resource-shrunk, signed):
```text
app/build/outputs/apk/playProd/release/SecureSignal-<version>-arm64-v8a.apk
```

---

## Syncing with Official Signal Updates

The `upstream` remote tracks `https://github.com/signalapp/Signal-Android.git`.

When a new official Signal release tag (e.g. `v8.37.0`) is published:

1. Fetch upstream tags and commits:
   ```bash
   git fetch upstream --tags
   ```
2. Apply upstream changes onto `main` (e.g., via diff/patch between the current base tag and the new tag, or merging into an update branch):
   ```bash
   git checkout -b update/8.37.0
   git diff v8.36.1..v8.37.0 | git apply --3way
   ```
3. Resolve any conflicts, test with `./gradlew :Signal-Android:assemblePlayProdRelease --console=plain`, merge back to `main`, and publish a new GitHub Release.

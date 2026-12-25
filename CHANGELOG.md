# Changelog

All notable changes to **SecureSignal** (built on **Signal-Android 8.36.1**):

## v8.39.5 (Build 179702)
- **Upstream Signal v8.39.5 Upgrade (244 commits from v8.36.1):**
  - Upgraded `libsignal` (`v0.108.8+`) and `RingRTC` (`v2.77+`) with H.265 codec support, smart flushing, and telecom call glare fixes.
  - Pulled in upstream fixes for background ConversationList ANRs, `MainActivity` listener leaks, tall/wide sticker previews, and intermediary chat read state.
  - Reset Signal's 90-day client expiration timer (`canonicalVersionCode = 1797`).
- **SecureSignal Polish:** Synced in-app `SecureSignalChangelog.kt`, updated `docs/index.html` static fallback, and fixed the F-Droid repository icon.

## v8.36.1 (Build 178022)
- **Samsung Galaxy S24 Ultra (One UI 6.1/7, Android 14/15) & Multi-Device Hardening:**
  - Upgraded `IncomingMessageObserver.ForegroundService` to `START_STICKY` with OS restart initialization so Android automatically revives the WebSocket if One UI / ColorOS reclaims RAM.
  - Added persisted 15-minute `WebSocketKeepAliveJobService` watchdog + Doze-safe `setExactAndAllowWhileIdle` recovery on Recents swipe-away.
  - Re-enabled Android 14/15 **Full-Screen Incoming Call** (`GRANT_FULL_SCREEN_INTENT`) and **Notifications** permission prompts (keeping all promo/PIN/backup megaphones disabled) so incoming calls wake a locked S24 Ultra screen.
  - Redesigned the **Unrestricted Battery** banner with a clear 1-tap `Allow` dialog (resetting any previous dismissal of the legacy *"missing Play Services"* banner).

## v8.36.1 (Build 178021)
- Fixed missing call and message notifications when the app is exited, swiped from Recents, or idle: permanently disabled broken Play Services FCM mode (`fcmEnabled = false`), refreshed server attributes (`fetchesMessages = true`), enforced 24/7 Doze-safe WebSocket `ForegroundService` (`AlarmSleepTimer`), and added automatic service recovery on Recents swipe-away (`onTaskRemoved`) and package updates.

## v8.36.1 (Build 178019)
- Fixed video-to-voice call transition flashing **"Reconnecting"** when turning off your camera mid-call: moved Camera2 start/stop/dispose onto a dedicated background executor so it never blocks RingRTC's call event thread, restored Signal's SoC-safe VP9 hardware codec denylist, and added a 2.5s grace window for transient reconnect events.

## v8.36.1 (Build 178018)
- Fixed Samsung One UI (Note10 / S24) tap-to-install by launching Android's native `ACTION_VIEW` FileProvider installer directly on Samsung & sideloaded installs.
- Restored original Signal **Debug log** viewer & submit screen in **Settings → Help** alongside the quick local **Debug Report**.

## v8.36.1 (Build 178017)
- Fixed received stickers (> 100 KB), emojis/jumbomoji, and `:colon:` inline emoji search using official Signal `EmojiTextView` logic and unblocking sticker/emoji asset downloads.
- Disabled `isShrinkResources` to match official Signal `v8.36.1` resource packaging.

## v8.36.1 (Build 178016)
- Added foreground-Activity confirmation launch and 6-second fallback watchdog for in-app updates.
- Added **Local Debug Report** generator (Copy / Share, 100% local) and **What's new in SecureSignal** catalog inside **Settings → Help**.

## v8.36.1 (Build 178015)
- Added **Burn-After-Reading** (`10s / 30s / 60s`) via long-press Send without altering the 12-hour chat timer.
- Added **100% On-Device Message Translation** via long-press message menu (powered offline by ML Kit).
- Added **Interactive In-Call PiP Controls** (Mute, Speaker, End Call) directly on the floating PiP window.
- Enforced strict **12-hour-only** chat disappearing timers across UI, Storage Sync, and Backup Restore.

## v8.36.1 (Build 178013–178014)
- Made Linked Devices history transfer background-safe with a *"Keep texting"* option, live notification, and guaranteed temporary archive cleanup.
- Displayed version + build number in **Settings → Help** and enabled check-for-updates on every app open.
- Hardened Duress Wipe to stop background/foreground services cleanly before wiping local data.

## v8.36.1 (Build 178007–178012)
- Always-on iOS-inspired UI redesign (grouped sections, toggles, chevrons, inline Search pill, hairline dividers, capsule composer, Cupertino slide transitions).
- 10 Themes (9 curated + Custom `#RRGGBB`) with True OLED Pitch Black (`#000000`), Solid/Tinted/Outlined outgoing bubbles, Circle/Squircle/Square avatars, and Wallpaper Dim slider.
- Hardened against malformed payment protobuf crash-loops, enforced Hidden Chats biometric lock across all entry paths, restored 24/7 WebSocket `ForegroundService` (`remoteMessaging`) + `BootReceiver`, smooth `1280px @ 24fps` screen sharing, and HD Wi-Fi video calls.

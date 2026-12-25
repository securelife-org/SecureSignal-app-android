package org.thoughtcrime.securesms.util

import org.thoughtcrime.securesms.BuildConfig

/**
 * Curated catalog of all features added to SecureSignal that are not native to official Signal.
 * Update this list whenever new SecureSignal features are added.
 */
object SecureSignalChangelog {

  fun buildFormattedText(): String {
    return buildString {
      appendLine("SecureSignal v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})")
      appendLine("Custom features built on top of Signal-Android:")
      appendLine()
      appendLine("NEW IN THIS RELEASE")
      appendLine("• Upgraded upstream Signal base from v8.36.1 to v8.39.5 (244 commits): libsignal v0.108.8+, RingRTC v2.77+, H.265 codec config, telecom glare fix, background ANR & MainActivity leak fixes, and fresh 90-day client lifetime")
      appendLine("• S24 Ultra (One UI / Android 14-15) & multi-device background hardening: START_STICKY WebSocket ForegroundService, 15m persisted JobScheduler watchdog, Android 14/15 full-screen call permission prompt & 1-tap Unrestricted Battery banner")
      appendLine("• Fixed background call & message notifications when app is exited or idle: permanently disabled broken FCM push mode, enforced 24/7 Doze-safe WebSocket ForegroundService, and added automatic restart on Recents swipe-away")
      appendLine("• Fixed video-to-voice call transition flashing Reconnecting when shutting off camera mid-call (async camera executor, SoC-safe VP9 config & 2.5s reconnect grace window)")
      appendLine("• Fixed received stickers, emojis/jumbomoji, and :colon: emoji search (restored official Signal EmojiTextView & unblocked sticker/emoji asset downloads)")
      appendLine("• Samsung One UI (Note10 / S24) direct APK installer fix + restored original Signal Debug Log in Settings → Help")
      appendLine("• Local Debug Report generator (Copy / Share diagnostics — zero cloud uploads)")
      appendLine("• What's New catalog right inside Settings → Help")
      appendLine()
      appendLine("STEALTH, PRIVACY & ANTI-FORENSICS")
      appendLine("• Strict 12-hour Disappearing Messages enforced across all chats, storage sync & backup restore")
      appendLine("• Native Burn-After-Reading (10s / 30s / 60s) via long-press Send without altering the 12h chat timer")
      appendLine("• Hidden Chats protected by biometric/PIN lock across all entry paths (including toolbar title long-press)")
      appendLine("• Duress Wipe PIN — silently wipes local databases, media, prefs & stops services on unlock")
      appendLine("• Panic Lock / Quick Lock toolbar button")
      appendLine("• Camouflage App Icons (Calculator, Clock, Calendar) & Disguised Notification presets")
      appendLine("• Hardened defaults: OLED Pitch Black ON, Screen Security ON, Incognito Keyboard ON, Phone Sharing Nobody, Auto-Download OFF, Vibration/Haptics completely removed")
      appendLine()
      appendLine("DESIGN, THEMES & MESSAGING UX")
      appendLine("• Always-on iOS-inspired UI: grouped cards, toggles, chevrons, inline Search pill, hairline dividers, capsule composer & Cupertino slide transitions")
      appendLine("• 10 Themes (9 curated + Custom #RRGGBB) with orthogonal True OLED Pitch Black (#000000)")
      appendLine("• Live Mini-Chat Preview, font size/family, Solid/Tinted/Outlined outgoing bubbles, Circle/Squircle/Square avatars & wallpaper dim slider")
      appendLine("• 100% On-Device Message Translation (long-press any message → Translate / Hide translation, works offline after one-time language pack download)")
      appendLine("• Larger jumbo & reaction emojis, double-tap message actions & compact chat list")
      appendLine()
      appendLine("CALLS, SCREEN SHARE & LINKED DEVICES")
      appendLine("• Interactive In-Call PiP Controls (Mute, Speaker, End Call) directly on the floating PiP window")
      appendLine("• Smooth 1280px @ 24fps screen sharing & HD Wi-Fi camera quality")
      appendLine("• Live In-Call Network Stats HUD, auto-decline unknown callers, hide self-view & double-tap PiP camera flip")
      appendLine("• Background-safe Linked Devices history transfer with 'Keep texting' option & automatic temp archive cleanup")
      appendLine()
      appendLine("BACKGROUND DELIVERY & AUTO-UPDATER")
      appendLine("• 24/7 WebSocket ForegroundService (IMPORTANCE_MIN) + BootReceiver for reliable background notifications & calls")
      appendLine("• Check-for-updates on every app open, silent background pre-download, SHA-256 verification, floating progress pill & auto-relaunch")
    }.trimEnd()
  }
}

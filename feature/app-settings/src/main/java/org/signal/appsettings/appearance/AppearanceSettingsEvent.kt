/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.appearance

import org.signal.core.ui.compose.theme.AppColorTheme

/**
 * Reminder that these events are logged, so don't include anything sensitive in the toString.
 */
sealed interface AppearanceSettingsEvent {

  /** The user tapped the navigation (back) icon. */
  data object NavigateBackClicked : AppearanceSettingsEvent

  /** The user picked [language] from the language list, which asks them to confirm the restart first. */
  data class LanguageSelected(val language: String) : AppearanceSettingsEvent

  /** The user accepted restarting the app to apply the new language. */
  data object LanguageChangeConfirmed : AppearanceSettingsEvent

  /** The user asked to visit the website from a dialog explaining that this copy of Signal cannot get the chosen language. */
  data object LanguageUnavailableWebsiteClicked : AppearanceSettingsEvent

  /** The user asked to open the Play Store's system settings to turn it back on. */
  data object PlayStoreSettingsClicked : AppearanceSettingsEvent

  /** The user asked to open Play Services' system settings to turn it back on. */
  data object PlayServicesSettingsClicked : AppearanceSettingsEvent

  /** Play's confirmation of the language pack download closed without the user accepting it. */
  data object LanguageDownloadConfirmationDeclined : AppearanceSettingsEvent

  /** The user asked to download the language pack again after a failure. */
  data object LanguageDownloadRetried : AppearanceSettingsEvent

  /** The user picked a theme from the theme list. */
  data class ThemeSelected(val theme: AppearanceSettingsState.Theme) : AppearanceSettingsEvent

  /** The user picked a color theme preset. */
  data class AppColorThemeSelected(val appColorTheme: AppColorTheme) : AppearanceSettingsEvent
  data class CustomAccentHexSaved(val hex: String) : AppearanceSettingsEvent
  data class BubbleCornerStyleSelected(val style: String) : AppearanceSettingsEvent
  data class CompactChatListToggled(val enabled: Boolean) : AppearanceSettingsEvent
  data class MessageFontSizeChanged(val size: Int) : AppearanceSettingsEvent
  data class AppFontFamilySelected(val family: String) : AppearanceSettingsEvent
  data class BubbleFillStyleSelected(val style: String) : AppearanceSettingsEvent
  data class WallpaperDimLevelChanged(val level: Float) : AppearanceSettingsEvent
  data class AvatarShapeSelected(val shape: String) : AppearanceSettingsEvent
  data class DoubleTapMessageActionSelected(val action: String) : AppearanceSettingsEvent

  /** The user toggled True OLED Pitch Black mode. */
  data class OledBlackModeToggled(val enabled: Boolean) : AppearanceSettingsEvent

  /** The user selected a sender name display format. */
  data class SenderNameFormatSelected(val format: AppearanceSettingsState.SenderNameFormat) : AppearanceSettingsEvent

  /** The user tapped the chat color and wallpaper row. */
  data object ChatColorAndWallpaperClicked : AppearanceSettingsEvent

  /** The user tapped the app icon row. */
  data object AppIconClicked : AppearanceSettingsEvent

  /** The user picked a message font size, in sp. */
  data class MessageFontSizeSelected(val size: Int) : AppearanceSettingsEvent

  /** The user tapped the navigation bar size row, which asks them to pick a size. */
  data object NavigationBarSizeClicked : AppearanceSettingsEvent

  /** The user picked a size in the navigation bar size dialog, but hasn't confirmed it yet. */
  data class NavigationBarSizeSelected(val isCompact: Boolean) : AppearanceSettingsEvent

  /** The user confirmed the size picked in the navigation bar size dialog. */
  data object NavigationBarSizeConfirmed : AppearanceSettingsEvent

  /** Dismisses whatever is in [AppearanceSettingsState.dialog]. */
  data object DialogDismissed : AppearanceSettingsEvent
}

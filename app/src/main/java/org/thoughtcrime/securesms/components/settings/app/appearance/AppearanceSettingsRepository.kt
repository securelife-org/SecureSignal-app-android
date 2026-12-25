/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance

import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import kotlinx.coroutines.flow.Flow
import org.signal.appsettings.appearance.AppearanceSettingsState
import org.signal.core.ui.compose.theme.AppColorTheme
import org.signal.core.util.AppUtil
import org.signal.locale.LanguageAvailability
import org.signal.locale.LanguageInstallStatus
import org.signal.storage.keyvalue.PlainTextKeyValueStore
import org.thoughtcrime.securesms.dependencies.AppDependencies
import org.thoughtcrime.securesms.jobs.EmojiSearchIndexDownloadJob
import org.thoughtcrime.securesms.keyvalue.SettingsValues
import org.thoughtcrime.securesms.keyvalue.SignalStore
import org.thoughtcrime.securesms.util.DynamicTheme

/**
 * All of the storage access behind [AppearanceSettingsViewModel].
 */
object AppearanceSettingsRepository {

  fun getLanguage(): String = PlainTextKeyValueStore.language

  fun getLanguageAvailability(language: String): LanguageAvailability = AppDependencies.languageSplitRepository.availability(language)

  fun installLanguage(language: String): Flow<LanguageInstallStatus> = AppDependencies.languageSplitRepository.install(language)

  fun confirmLanguageDownload(sessionId: Int, launcher: ActivityResultLauncher<IntentSenderRequest>) {
    AppDependencies.languageSplitRepository.confirm(sessionId, launcher)
  }

  /** Stores the new language and restarts the app so it takes effect. */
  fun applyLanguage(language: String) {
    PlainTextKeyValueStore.language = language
    EmojiSearchIndexDownloadJob.scheduleImmediately()
    AppUtil.restart(AppDependencies.application)
  }

  fun getTheme(): AppearanceSettingsState.Theme = SignalStore.settings.theme.toAppearanceTheme()

  fun setTheme(theme: AppearanceSettingsState.Theme) {
    SignalStore.settings.theme = theme.toSettingsTheme()
  }

  fun getAppColorTheme(): AppColorTheme = AppColorTheme.fromId(SignalStore.settings.appColorTheme)

  fun setAppColorTheme(theme: AppColorTheme) {
    SignalStore.settings.appColorTheme = theme.id
  }

  fun getCustomAccentHex(): String = SignalStore.settings.customAccentHex

  fun setCustomAccentHex(hex: String) {
    SignalStore.settings.customAccentHex = hex
  }

  fun getBubbleCornerStyle(): String = SignalStore.settings.bubbleCornerStyle

  fun setBubbleCornerStyle(style: String) {
    SignalStore.settings.bubbleCornerStyle = style
  }

  fun isCompactChatListEnabled(): Boolean = SignalStore.settings.isCompactChatListEnabled

  fun setCompactChatListEnabled(enabled: Boolean) {
    SignalStore.settings.isCompactChatListEnabled = enabled
  }

  fun getAppFontFamily(): String = SignalStore.settings.appFontFamily
  fun setAppFontFamily(family: String) { SignalStore.settings.appFontFamily = family }

  fun getBubbleFillStyle(): String = SignalStore.settings.bubbleFillStyle
  fun setBubbleFillStyle(style: String) { SignalStore.settings.bubbleFillStyle = style }

  fun getWallpaperDimLevel(): Float = SignalStore.settings.wallpaperDimLevel
  fun setWallpaperDimLevel(level: Float) { SignalStore.settings.wallpaperDimLevel = level }

  fun getAvatarShape(): String = SignalStore.settings.avatarShape
  fun setAvatarShape(shape: String) { SignalStore.settings.avatarShape = shape }

  fun getDoubleTapMessageAction(): String = SignalStore.settings.doubleTapMessageAction
  fun setDoubleTapMessageAction(action: String) { SignalStore.settings.doubleTapMessageAction = action }

  fun isMaterialYouSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

  fun isOledBlackModeEnabled(): Boolean = SignalStore.settings.isOledBlackModeEnabled

  fun setOledBlackModeEnabled(enabled: Boolean) {
    SignalStore.settings.isOledBlackModeEnabled = enabled
  }

  fun getSenderNameFormat(): AppearanceSettingsState.SenderNameFormat =
    SignalStore.settings.senderNameFormat.toAppearanceSenderNameFormat()

  fun setSenderNameFormat(format: AppearanceSettingsState.SenderNameFormat) {
    SignalStore.settings.senderNameFormat = format.toSettingsSenderNameFormat()
  }

  fun getMessageFontSize(): Int = SignalStore.settings.messageFontSize

  fun setMessageFontSize(size: Int) {
    SignalStore.settings.messageFontSize = size
  }

  fun isCompactNavigationBar(): Boolean = SignalStore.settings.useCompactNavigationBar

  fun setCompactNavigationBar(isCompact: Boolean) {
    SignalStore.settings.useCompactNavigationBar = isCompact
  }

  fun isSystemThemeAvailable(): Boolean = DynamicTheme.systemThemeAvailable()

  fun isAppIconSupported(): Boolean = Build.VERSION.SDK_INT >= 26
}

fun LanguageInstallStatus.Failed.toLanguageDownloadFailure(): AppearanceSettingsState.LanguageDownloadFailure {
  return when {
    isStorageFull -> AppearanceSettingsState.LanguageDownloadFailure.Storage
    isPermanent -> AppearanceSettingsState.LanguageDownloadFailure.PlayUnavailable
    else -> AppearanceSettingsState.LanguageDownloadFailure.RetryableError(playErrorCode)
  }
}

fun SettingsValues.Theme.toAppearanceTheme(): AppearanceSettingsState.Theme {
  return when (this) {
    SettingsValues.Theme.SYSTEM -> AppearanceSettingsState.Theme.SYSTEM
    SettingsValues.Theme.LIGHT -> AppearanceSettingsState.Theme.LIGHT
    SettingsValues.Theme.DARK -> AppearanceSettingsState.Theme.DARK
  }
}

fun AppearanceSettingsState.Theme.toSettingsTheme(): SettingsValues.Theme {
  return when (this) {
    AppearanceSettingsState.Theme.SYSTEM -> SettingsValues.Theme.SYSTEM
    AppearanceSettingsState.Theme.LIGHT -> SettingsValues.Theme.LIGHT
    AppearanceSettingsState.Theme.DARK -> SettingsValues.Theme.DARK
  }
}

fun SettingsValues.SenderNameFormat.toAppearanceSenderNameFormat(): AppearanceSettingsState.SenderNameFormat {
  return when (this) {
    SettingsValues.SenderNameFormat.DEFAULT -> AppearanceSettingsState.SenderNameFormat.DEFAULT
    SettingsValues.SenderNameFormat.GIVEN_FIRST -> AppearanceSettingsState.SenderNameFormat.GIVEN_FIRST
    SettingsValues.SenderNameFormat.USERNAME_ONLY -> AppearanceSettingsState.SenderNameFormat.USERNAME_ONLY
    SettingsValues.SenderNameFormat.SHORT_FIRST_LAST_INITIAL -> AppearanceSettingsState.SenderNameFormat.SHORT_FIRST_LAST_INITIAL
    SettingsValues.SenderNameFormat.CONTACT_FIRST -> AppearanceSettingsState.SenderNameFormat.CONTACT_FIRST
  }
}

fun AppearanceSettingsState.SenderNameFormat.toSettingsSenderNameFormat(): SettingsValues.SenderNameFormat {
  return when (this) {
    AppearanceSettingsState.SenderNameFormat.DEFAULT -> SettingsValues.SenderNameFormat.DEFAULT
    AppearanceSettingsState.SenderNameFormat.GIVEN_FIRST -> SettingsValues.SenderNameFormat.GIVEN_FIRST
    AppearanceSettingsState.SenderNameFormat.USERNAME_ONLY -> SettingsValues.SenderNameFormat.USERNAME_ONLY
    AppearanceSettingsState.SenderNameFormat.SHORT_FIRST_LAST_INITIAL -> SettingsValues.SenderNameFormat.SHORT_FIRST_LAST_INITIAL
    AppearanceSettingsState.SenderNameFormat.CONTACT_FIRST -> SettingsValues.SenderNameFormat.CONTACT_FIRST
  }
}

/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.appearance

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import org.signal.appsettings.appearance.AppearanceSettingsAction
import org.signal.appsettings.appearance.AppearanceSettingsEvent
import org.signal.appsettings.appearance.AppearanceSettingsState
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.AppSettingsRoute
import org.signal.appsettings.routes.navigateBack
import org.signal.appsettings.routes.navigateTo
import org.signal.core.ui.compose.EventDrivenViewModel
import org.signal.core.util.logging.Log

/**
 * Drives [org.signal.appsettings.appearance.AppearanceSettingsScreen]. Navigation goes straight to [parentEventEmitter].
 */
class AppearanceSettingsViewModel(
  private val parentEventEmitter: (AppSettingsNavigationEvent) -> Unit
) : EventDrivenViewModel<AppearanceSettingsEvent>(TAG) {

  companion object {
    private val TAG = Log.tag(AppearanceSettingsViewModel::class)
  }

  private val _state = MutableStateFlow(readState())
  private val _actions = Channel<AppearanceSettingsAction>(Channel.BUFFERED)

  val state: StateFlow<AppearanceSettingsState> = _state.asStateFlow()
  val actions: Flow<AppearanceSettingsAction> = _actions.receiveAsFlow()

  override suspend fun processEvent(event: AppearanceSettingsEvent) {
    when (event) {
      AppearanceSettingsEvent.NavigateBackClicked -> parentEventEmitter.navigateBack()

      is AppearanceSettingsEvent.LanguageSelected -> {
        _state.update { it.copy(dialog = AppearanceSettingsState.Dialog.ConfirmLanguageChange(event.language)) }
      }

      AppearanceSettingsEvent.LanguageChangeConfirmed -> {
        val dialog = _state.value.dialog as? AppearanceSettingsState.Dialog.ConfirmLanguageChange ?: return
        _state.update { it.copy(language = dialog.language, dialog = AppearanceSettingsState.Dialog.None) }
        AppearanceSettingsRepository.applyLanguage(dialog.language)
      }

      is AppearanceSettingsEvent.ThemeSelected -> {
        AppearanceSettingsRepository.setTheme(event.theme)
        _state.update { it.copy(theme = event.theme) }
        _actions.send(AppearanceSettingsAction.ApplySplashScreenTheme(event.theme))
      }

      is AppearanceSettingsEvent.AppColorThemeSelected -> {
        if (event.appColorTheme == org.signal.core.ui.compose.theme.AppColorTheme.CUSTOM) {
          _state.update { it.copy(dialog = AppearanceSettingsState.Dialog.CustomAccentHex) }
        } else {
          AppearanceSettingsRepository.setAppColorTheme(event.appColorTheme)
          _state.update { it.copy(appColorTheme = event.appColorTheme) }
          _actions.send(AppearanceSettingsAction.RecreateTheme)
        }
      }

      is AppearanceSettingsEvent.CustomAccentHexSaved -> {
        val normalized = if (event.hex.startsWith("#")) event.hex.trim() else "#${event.hex.trim()}"
        AppearanceSettingsRepository.setCustomAccentHex(normalized)
        AppearanceSettingsRepository.setAppColorTheme(org.signal.core.ui.compose.theme.AppColorTheme.CUSTOM)
        _state.update {
          it.copy(
            appColorTheme = org.signal.core.ui.compose.theme.AppColorTheme.CUSTOM,
            customAccentHex = normalized,
            dialog = AppearanceSettingsState.Dialog.None
          )
        }
        _actions.send(AppearanceSettingsAction.RecreateTheme)
      }

      is AppearanceSettingsEvent.BubbleCornerStyleSelected -> {
        AppearanceSettingsRepository.setBubbleCornerStyle(event.style)
        _state.update { it.copy(bubbleCornerStyle = event.style) }
      }

      is AppearanceSettingsEvent.CompactChatListToggled -> {
        AppearanceSettingsRepository.setCompactChatListEnabled(event.enabled)
        _state.update { it.copy(isCompactChatListEnabled = event.enabled) }
      }

      is AppearanceSettingsEvent.MessageFontSizeChanged -> {
        AppearanceSettingsRepository.setMessageFontSize(event.size)
        _state.update { it.copy(messageFontSize = event.size) }
      }

      is AppearanceSettingsEvent.AppFontFamilySelected -> {
        AppearanceSettingsRepository.setAppFontFamily(event.family)
        _state.update { it.copy(appFontFamily = event.family) }
        _actions.send(AppearanceSettingsAction.RecreateTheme)
      }

      is AppearanceSettingsEvent.BubbleFillStyleSelected -> {
        AppearanceSettingsRepository.setBubbleFillStyle(event.style)
        _state.update { it.copy(bubbleFillStyle = event.style) }
      }

      is AppearanceSettingsEvent.WallpaperDimLevelChanged -> {
        AppearanceSettingsRepository.setWallpaperDimLevel(event.level)
        _state.update { it.copy(wallpaperDimLevel = event.level) }
      }

      is AppearanceSettingsEvent.AvatarShapeSelected -> {
        AppearanceSettingsRepository.setAvatarShape(event.shape)
        _state.update { it.copy(avatarShape = event.shape) }
      }

      is AppearanceSettingsEvent.DoubleTapMessageActionSelected -> {
        AppearanceSettingsRepository.setDoubleTapMessageAction(event.action)
        _state.update { it.copy(doubleTapMessageAction = event.action) }
      }

      is AppearanceSettingsEvent.OledBlackModeToggled -> {
        AppearanceSettingsRepository.setOledBlackModeEnabled(event.enabled)
        _state.update { it.copy(isOledBlackModeEnabled = event.enabled) }
        _actions.send(AppearanceSettingsAction.RecreateTheme)
      }

      is AppearanceSettingsEvent.SenderNameFormatSelected -> {
        AppearanceSettingsRepository.setSenderNameFormat(event.format)
        _state.update { it.copy(senderNameFormat = event.format) }
      }

      AppearanceSettingsEvent.ChatColorAndWallpaperClicked -> parentEventEmitter.navigateTo(AppSettingsRoute.AppearanceRoute.Wallpaper)

      AppearanceSettingsEvent.AppIconClicked -> parentEventEmitter.navigateTo(AppSettingsRoute.AppearanceRoute.AppIconSelection)

      is AppearanceSettingsEvent.MessageFontSizeSelected -> {
        AppearanceSettingsRepository.setMessageFontSize(event.size)
        _state.update { it.copy(messageFontSize = event.size) }
      }

      AppearanceSettingsEvent.NavigationBarSizeClicked -> {
        _state.update { it.copy(dialog = AppearanceSettingsState.Dialog.NavigationBarSize(isCompact = it.isCompactNavigationBar)) }
      }

      is AppearanceSettingsEvent.NavigationBarSizeSelected -> {
        val dialog = _state.value.dialog as? AppearanceSettingsState.Dialog.NavigationBarSize ?: return
        _state.update { it.copy(dialog = dialog.copy(isCompact = event.isCompact)) }
      }

      AppearanceSettingsEvent.NavigationBarSizeConfirmed -> {
        val dialog = _state.value.dialog as? AppearanceSettingsState.Dialog.NavigationBarSize ?: return
        AppearanceSettingsRepository.setCompactNavigationBar(dialog.isCompact)
        _state.update { it.copy(isCompactNavigationBar = dialog.isCompact, dialog = AppearanceSettingsState.Dialog.None) }
      }

      AppearanceSettingsEvent.DialogDismissed -> _state.update { it.copy(dialog = AppearanceSettingsState.Dialog.None) }
    }
  }

  private fun readState(): AppearanceSettingsState {
    return AppearanceSettingsState(
      language = AppearanceSettingsRepository.getLanguage(),
      theme = AppearanceSettingsRepository.getTheme(),
      appColorTheme = AppearanceSettingsRepository.getAppColorTheme(),
      customAccentHex = AppearanceSettingsRepository.getCustomAccentHex(),
      bubbleCornerStyle = AppearanceSettingsRepository.getBubbleCornerStyle(),
      isCompactChatListEnabled = AppearanceSettingsRepository.isCompactChatListEnabled(),
      appFontFamily = AppearanceSettingsRepository.getAppFontFamily(),
      bubbleFillStyle = AppearanceSettingsRepository.getBubbleFillStyle(),
      wallpaperDimLevel = AppearanceSettingsRepository.getWallpaperDimLevel(),
      avatarShape = AppearanceSettingsRepository.getAvatarShape(),
      doubleTapMessageAction = AppearanceSettingsRepository.getDoubleTapMessageAction(),
      isOledBlackModeEnabled = AppearanceSettingsRepository.isOledBlackModeEnabled(),
      isMaterialYouSupported = AppearanceSettingsRepository.isMaterialYouSupported(),
      senderNameFormat = AppearanceSettingsRepository.getSenderNameFormat(),
      messageFontSize = AppearanceSettingsRepository.getMessageFontSize(),
      isCompactNavigationBar = AppearanceSettingsRepository.isCompactNavigationBar(),
      isSystemThemeAvailable = AppearanceSettingsRepository.isSystemThemeAvailable(),
      isAppIconSupported = AppearanceSettingsRepository.isAppIconSupported()
    )
  }
}

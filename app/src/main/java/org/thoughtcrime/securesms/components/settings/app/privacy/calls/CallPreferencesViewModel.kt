/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.privacy.calls

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import org.signal.appsettings.privacy.calls.CallPreferencesAction
import org.signal.appsettings.privacy.calls.CallPreferencesEvent
import org.signal.appsettings.privacy.calls.CallPreferencesState
import org.signal.core.ui.compose.EventDrivenViewModel
import org.signal.core.util.logging.Log

/**
 * Drives [org.signal.appsettings.privacy.calls.CallPreferencesScreen].
 */
class CallPreferencesViewModel : EventDrivenViewModel<CallPreferencesEvent>(TAG) {

  companion object {
    private val TAG = Log.tag(CallPreferencesViewModel::class)
  }

  private val _state = MutableStateFlow(CallPreferencesState())
  private val _actions = Channel<CallPreferencesAction>(Channel.BUFFERED)

  val state: StateFlow<CallPreferencesState> = _state.asStateFlow()
  val actions: Flow<CallPreferencesAction> = _actions.receiveAsFlow()

  init {
    refresh()
  }

  override suspend fun processEvent(event: CallPreferencesEvent) {
    when (event) {
      CallPreferencesEvent.ScreenResumed -> refresh()
      CallPreferencesEvent.NavigateBackClicked -> _actions.send(CallPreferencesAction.NavigateBack)

      is CallPreferencesEvent.PipCornerSelected -> {
        CallPreferencesRepository.setPipCorner(event.corner)
        refresh()
      }

      is CallPreferencesEvent.RememberPipPositionToggled -> {
        CallPreferencesRepository.setRememberPipPositionEnabled(event.enabled)
        refresh()
      }

      is CallPreferencesEvent.MirrorFrontCameraToggled -> {
        CallPreferencesRepository.setMirrorFrontCameraEnabled(event.enabled)
        refresh()
      }

      is CallPreferencesEvent.HideSelfViewToggled -> {
        CallPreferencesRepository.setHideSelfViewEnabled(event.enabled)
        refresh()
      }

      is CallPreferencesEvent.AutoDeclineUnknownCallersToggled -> {
        CallPreferencesRepository.setAutoDeclineUnknownCallersEnabled(event.enabled)
        refresh()
      }

      is CallPreferencesEvent.KeepCameraOnScreenOffToggled -> {
        CallPreferencesRepository.setKeepCameraOnScreenOffEnabled(event.enabled)
        refresh()
      }

      is CallPreferencesEvent.ScreenShareFramingSelected -> {
        CallPreferencesRepository.setScreenShareFraming(event.framing)
        refresh()
      }

      is CallPreferencesEvent.NetworkHudToggled -> {
        CallPreferencesRepository.setNetworkHudEnabled(event.enabled)
        refresh()
      }

      CallPreferencesEvent.ProximityModeClicked -> {
        _state.update { it.copy(dialog = CallPreferencesState.Dialog.ProximityModePicker) }
      }

      is CallPreferencesEvent.ProximityModeSelected -> {
        _state.update { it.copy(dialog = CallPreferencesState.Dialog.None) }
        CallPreferencesRepository.setProximityMode(event.mode)
        refresh()
      }

      CallPreferencesEvent.DialogDismissed -> {
        _state.update { it.copy(dialog = CallPreferencesState.Dialog.None) }
      }
    }
  }

  private fun refresh() {
    _state.update {
      it.copy(
        pipCorner = CallPreferencesRepository.getPipCorner(),
        rememberPipPosition = CallPreferencesRepository.isRememberPipPositionEnabled(),
        mirrorFrontCamera = CallPreferencesRepository.isMirrorFrontCameraEnabled(),
        keepCameraOnScreenOff = CallPreferencesRepository.isKeepCameraOnScreenOffEnabled(),
        screenShareFraming = CallPreferencesRepository.getScreenShareFraming(),
        networkHudEnabled = CallPreferencesRepository.isNetworkHudEnabled(),
        proximityMode = CallPreferencesRepository.getProximityMode()
      )
    }
  }
}

/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.privacy.calls

/**
 * Reminder that these events are logged, so don't include anything sensitive in the toString.
 */
sealed interface CallPreferencesEvent {
  data object ScreenResumed : CallPreferencesEvent
  data object NavigateBackClicked : CallPreferencesEvent
  data class PipCornerSelected(val corner: String) : CallPreferencesEvent
  data class RememberPipPositionToggled(val enabled: Boolean) : CallPreferencesEvent
  data class MirrorFrontCameraToggled(val enabled: Boolean) : CallPreferencesEvent
  data class HideSelfViewToggled(val enabled: Boolean) : CallPreferencesEvent
  data class AutoDeclineUnknownCallersToggled(val enabled: Boolean) : CallPreferencesEvent
  data class KeepCameraOnScreenOffToggled(val enabled: Boolean) : CallPreferencesEvent
  data class ScreenShareFramingSelected(val framing: String) : CallPreferencesEvent
  data class NetworkHudToggled(val enabled: Boolean) : CallPreferencesEvent
  data object ProximityModeClicked : CallPreferencesEvent
  data class ProximityModeSelected(val mode: CallPreferencesState.ProximityMode) : CallPreferencesEvent
  data object DialogDismissed : CallPreferencesEvent
}

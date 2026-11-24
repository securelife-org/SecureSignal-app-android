/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.privacy.calls

/**
 * Everything [CallPreferencesScreen] needs to render.
 */
data class CallPreferencesState(
  val pipCorner: String = "bottom_right",
  val rememberPipPosition: Boolean = true,
  val mirrorFrontCamera: Boolean = true,
  val keepCameraOnScreenOff: Boolean = true,
  val screenShareFraming: String = "fit",
  val networkHudEnabled: Boolean = false,
  val proximityMode: ProximityMode = ProximityMode.STANDARD,
  val dialog: Dialog = Dialog.None
) {

  enum class ProximityMode(val serializedValue: String) {
    STANDARD("standard"),
    DELAYED("delayed"),
    DISABLED("disabled");

    companion object {
      fun fromSerialized(value: String): ProximityMode {
        return entries.firstOrNull { it.serializedValue == value } ?: STANDARD
      }
    }
  }

  /** Whichever dialog the screen is showing, if any. */
  sealed interface Dialog {
    data object None : Dialog
    data object ProximityModePicker : Dialog
  }
}

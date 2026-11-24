/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.privacy.calls

import org.signal.appsettings.privacy.calls.CallPreferencesState.ProximityMode
import org.thoughtcrime.securesms.keyvalue.SettingsValues
import org.thoughtcrime.securesms.keyvalue.SignalStore

/**
 * Storage access behind [CallPreferencesViewModel].
 */
object CallPreferencesRepository {

  fun getPipCorner(): String = SignalStore.settings.callPipDefaultCorner.serialize()

  fun setPipCorner(serialized: String) {
    val corner = SettingsValues.CallPipCorner.deserialize(serialized)
    SignalStore.settings.callPipDefaultCorner = corner
    SignalStore.settings.callPipLastCorner = corner
  }

  fun isRememberPipPositionEnabled(): Boolean = SignalStore.settings.callPipRememberPosition

  fun setRememberPipPositionEnabled(enabled: Boolean) {
    SignalStore.settings.callPipRememberPosition = enabled
  }

  fun isMirrorFrontCameraEnabled(): Boolean = SignalStore.settings.isMirrorFrontCameraEnabled

  fun setMirrorFrontCameraEnabled(enabled: Boolean) {
    SignalStore.settings.isMirrorFrontCameraEnabled = enabled
  }

  fun isHideSelfViewEnabled(): Boolean = SignalStore.settings.isHideSelfViewEnabled

  fun setHideSelfViewEnabled(enabled: Boolean) {
    SignalStore.settings.isHideSelfViewEnabled = enabled
  }

  fun isAutoDeclineUnknownCallersEnabled(): Boolean = SignalStore.settings.isAutoDeclineUnknownCallersEnabled

  fun setAutoDeclineUnknownCallersEnabled(enabled: Boolean) {
    SignalStore.settings.isAutoDeclineUnknownCallersEnabled = enabled
  }

  fun isKeepCameraOnScreenOffEnabled(): Boolean = SignalStore.settings.isKeepCameraOnScreenOffEnabled

  fun setKeepCameraOnScreenOffEnabled(enabled: Boolean) {
    SignalStore.settings.isKeepCameraOnScreenOffEnabled = enabled
  }

  fun getScreenShareFraming(): String = SignalStore.settings.screenShareFramingMode.serialize()

  fun setScreenShareFraming(serialized: String) {
    SignalStore.settings.screenShareFramingMode = SettingsValues.ScreenShareFramingMode.deserialize(serialized)
  }

  fun isNetworkHudEnabled(): Boolean = SignalStore.settings.isCallNetworkHudEnabled

  fun setNetworkHudEnabled(enabled: Boolean) {
    SignalStore.settings.isCallNetworkHudEnabled = enabled
  }

  fun getProximityMode(): ProximityMode {
    return ProximityMode.fromSerialized(SignalStore.settings.callProximityMode.serialize())
  }

  fun setProximityMode(mode: ProximityMode) {
    SignalStore.settings.callProximityMode = SettingsValues.CallProximityMode.deserialize(mode.serializedValue)
  }
}

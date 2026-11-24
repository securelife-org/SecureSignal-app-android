/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.dependencies

import org.signal.core.ui.CoreUiDependencies
import org.thoughtcrime.securesms.BuildConfig
import org.thoughtcrime.securesms.keyvalue.SignalStore

object CoreUiDependenciesProvider : CoreUiDependencies.Provider {
  override fun providePackageId(): String {
    return BuildConfig.APPLICATION_ID
  }

  override fun provideIsIncognitoKeyboardEnabled(): Boolean {
    return SignalStore.settings.isIncognitoKeyboardEnabled
  }

  override fun provideIsScreenSecurityEnabled(): Boolean {
    return SignalStore.settings.isScreenSecurityEnabled
  }

  override fun provideIsOledBlackModeEnabled(): Boolean {
    return SignalStore.settings.isOledBlackModeEnabled
  }

  override fun provideAppColorTheme(): String {
    return SignalStore.settings.appColorTheme
  }

  override fun provideCustomAccentHex(): String {
    return SignalStore.settings.customAccentHex
  }

  override fun provideAppFontFamily(): String {
    return SignalStore.settings.appFontFamily
  }
}

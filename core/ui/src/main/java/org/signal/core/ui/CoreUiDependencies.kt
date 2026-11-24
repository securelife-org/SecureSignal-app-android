/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui

import android.app.Application
import androidx.annotation.VisibleForTesting

object CoreUiDependencies {

  private lateinit var _application: Application
  private lateinit var _provider: Provider

  fun init(application: Application, provider: Provider) {
    if (this::_provider.isInitialized) {
      return
    }

    _application = application
    _provider = provider
  }

  /**
   * Replaces any existing provider, unlike [init]. Only for use in tests.
   */
  @VisibleForTesting
  fun testInject(application: Application, provider: Provider) {
    _application = application
    _provider = provider
  }

  val application: Application
    get() = _application

  val packageId: String
    get() = _provider.providePackageId()

  val isIncognitoKeyboardEnabled: Boolean
    get() = _provider.provideIsIncognitoKeyboardEnabled()

  val isScreenSecurityEnabled: Boolean
    get() = _provider.provideIsScreenSecurityEnabled()

  val isOledBlackModeEnabled: Boolean
    get() = if (this::_provider.isInitialized) _provider.provideIsOledBlackModeEnabled() else false

  val appColorTheme: String
    get() = if (this::_provider.isInitialized) _provider.provideAppColorTheme() else "stealth_emerald"

  val customAccentHex: String
    get() = if (this::_provider.isInitialized) _provider.provideCustomAccentHex() else "#00E676"

  val appFontFamily: String
    get() = if (this::_provider.isInitialized) _provider.provideAppFontFamily() else "default"

  interface Provider {
    fun providePackageId(): String
    fun provideIsIncognitoKeyboardEnabled(): Boolean
    fun provideIsScreenSecurityEnabled(): Boolean
    fun provideIsOledBlackModeEnabled(): Boolean = false
    fun provideAppColorTheme(): String = "stealth_emerald"
    fun provideCustomAccentHex(): String = "#00E676"
    fun provideAppFontFamily(): String = "default"
  }
}

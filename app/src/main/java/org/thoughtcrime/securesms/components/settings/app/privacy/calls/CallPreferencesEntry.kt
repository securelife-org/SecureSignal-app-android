/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.privacy.calls

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.signal.appsettings.privacy.calls.CallPreferencesAction
import org.signal.appsettings.privacy.calls.CallPreferencesEvent
import org.signal.appsettings.privacy.calls.CallPreferencesScreen
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.navigateBack
import org.signal.core.ui.compose.CollectActions

/**
 * Hosts [CallPreferencesScreen], navigating back through [parentEventEmitter].
 */
@Composable
fun CallPreferencesEntry(parentEventEmitter: (AppSettingsNavigationEvent) -> Unit) {
  val viewModel: CallPreferencesViewModel = viewModel { CallPreferencesViewModel() }
  val state by viewModel.state.collectAsStateWithLifecycle()

  LifecycleResumeEffect(Unit) {
    viewModel.onEvent(CallPreferencesEvent.ScreenResumed)
    onPauseOrDispose { }
  }

  CollectActions(viewModel.actions) { action ->
    when (action) {
      CallPreferencesAction.NavigateBack -> parentEventEmitter.navigateBack()
    }
  }

  CallPreferencesScreen(
    state = state,
    onEvent = viewModel::onEvent
  )
}

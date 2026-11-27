/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.chats.hidden

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.signal.appsettings.R as AppSettingsR
import org.signal.appsettings.chats.hidden.HiddenChatsScreen
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.core.ui.biometrics.rememberBiometricsAuthentication
import org.signal.core.ui.compose.Buttons
import org.signal.core.ui.compose.CollectActions
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons

@Composable
fun HiddenChatsEntry(
  parentEventEmitter: (AppSettingsNavigationEvent) -> Unit
) {
  var unlocked by rememberSaveable { mutableStateOf(false) }
  var initialPromptShown by rememberSaveable { mutableStateOf(false) }

  val biometrics = rememberBiometricsAuthentication(
    promptTitle = stringResource(AppSettingsR.string.ChatsSettingsScreen__unlock_to_manage_hidden_chats)
  )

  LaunchedEffect(unlocked) {
    if (!unlocked && !initialPromptShown) {
      initialPromptShown = true
      biometrics.withBiometricsAuthentication {
        unlocked = true
      }
    }
  }

  if (!unlocked) {
    Scaffolds.Settings(
      title = stringResource(AppSettingsR.string.ChatsSettingsScreen__hidden_chats),
      onNavigationClick = { parentEventEmitter(AppSettingsNavigationEvent.NavigateBack()) },
      navigationIcon = SignalIcons.ChevronLeftIos.imageVector,
      navigationContentDescription = stringResource(AppSettingsR.string.ChatsSettingsScreen__go_back)
    ) { paddingValues ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Icon(
          imageVector = SignalIcons.Lock.imageVector,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(AppSettingsR.string.ChatsSettingsScreen__unlock_to_manage_hidden_chats),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Buttons.LargeTonal(
          onClick = {
            biometrics.withBiometricsAuthentication {
              unlocked = true
            }
          }
        ) {
          Text(text = stringResource(AppSettingsR.string.ChatsSettingsScreen__hidden_chats))
        }
      }
    }
    return
  }

  val viewModel: HiddenChatsViewModel = viewModel { HiddenChatsViewModel(parentEventEmitter) }
  val state by viewModel.state.collectAsStateWithLifecycle()
  val activity = LocalActivity.current

  CollectActions(viewModel.actions) { intent ->
    activity?.startActivity(intent)
  }

  HiddenChatsScreen(
    state = state,
    onEvent = viewModel::onEvent
  )
}

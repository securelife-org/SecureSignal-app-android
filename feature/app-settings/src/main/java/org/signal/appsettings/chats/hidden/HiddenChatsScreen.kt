/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.chats.hidden

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.signal.appsettings.AppSettingsLazyColumn
import org.signal.appsettings.R
import org.signal.core.ui.compose.Buttons
import org.signal.core.ui.compose.DayNightPreviews
import org.signal.core.ui.compose.Dialogs
import org.signal.core.ui.compose.Dividers
import org.signal.core.ui.compose.Rows
import org.signal.core.ui.compose.Rows.TextAndLabel
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons
import org.signal.core.ui.compose.SignalPreviewWrapper
import org.signal.core.ui.R as CoreUiR

@Composable
fun HiddenChatsScreen(
  state: HiddenChatsState,
  onEvent: (HiddenChatsEvent) -> Unit
) {
  LifecycleResumeEffect(Unit) {
    onEvent(HiddenChatsEvent.Refresh)
    onPauseOrDispose {}
  }

  Scaffolds.Settings(
    title = stringResource(R.string.HiddenChatsScreen__title),
    onNavigationClick = { onEvent(HiddenChatsEvent.NavigateBackClicked) },
    navigationIcon = SignalIcons.ChevronLeftIos.imageVector,
    navigationContentDescription = stringResource(CoreUiR.string.CloseButton__content_description),
    actions = {
      if (!state.isLoading && state.hiddenChats.isNotEmpty()) {
        IconButton(onClick = { onEvent(HiddenChatsEvent.AddHiddenChatClicked) }) {
          Icon(
            imageVector = SignalIcons.Plus.imageVector,
            contentDescription = stringResource(R.string.HiddenChatsScreen__hide_a_chat)
          )
        }
      }
    },
    expandableTitle = true
  ) { paddingValues ->
    when {
      state.isLoading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator()
        }
      }

      state.hiddenChats.isEmpty() -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = SignalIcons.Lock.imageVector,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
          )
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.HiddenChatsScreen__empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.HiddenChatsScreen__empty_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(24.dp))
          Buttons.MediumTonal(
            onClick = { onEvent(HiddenChatsEvent.AddHiddenChatClicked) }
          ) {
            Text(text = stringResource(R.string.HiddenChatsScreen__hide_a_chat))
          }
        }
      }

      else -> {
        AppSettingsLazyColumn(
          scaffoldPadding = paddingValues
        ) {
          items(state.hiddenChats, key = { it.threadId }) { item ->
            Rows.TextRow(
              onClick = { onEvent(HiddenChatsEvent.OpenHiddenChatClicked(item.threadId)) },
              text = {
                TextAndLabel(
                  text = item.recipientTitle
                )
                if (item.unreadCount > 0) {
                  Text(
                    text = item.unreadCount.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp)
                  )
                }
                TextButton(onClick = { onEvent(HiddenChatsEvent.UnhideChatClicked(item.threadId)) }) {
                  Text(text = stringResource(R.string.HiddenChatsScreen__unhide))
                }
              }
            )
          }

          item {
            Dividers.Default()
          }

          item {
            Rows.TextRow(
              icon = SignalIcons.Plus.imageVector,
              text = stringResource(R.string.HiddenChatsScreen__hide_a_chat),
              onClick = { onEvent(HiddenChatsEvent.AddHiddenChatClicked) }
            )
          }
        }
      }
    }
  }

  if (state.showAddChatDialog) {
    AddHiddenChatDialog(
      availableChats = state.availableChats,
      onChatSelected = { onEvent(HiddenChatsEvent.HideChatSelected(it)) },
      onDismiss = { onEvent(HiddenChatsEvent.DismissAddChatDialog) }
    )
  }
}

@Composable
private fun AddHiddenChatDialog(
  availableChats: List<HiddenChatItem>,
  onChatSelected: (Long) -> Unit,
  onDismiss: () -> Unit
) {
  Dialogs.BaseAlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(text = stringResource(R.string.HiddenChatsScreen__pick_chat_title)) },
    text = {
      if (availableChats.isEmpty()) {
        Text(
          text = stringResource(R.string.HiddenChatsScreen__no_available_chats),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp)
        ) {
          items(availableChats, key = { it.threadId }) { item ->
            Rows.TextRow(
              text = item.recipientTitle,
              onClick = { onChatSelected(item.threadId) }
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(android.R.string.cancel))
      }
    },
    modifier = Modifier
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun HiddenChatsScreenEmptyPreview() {
  HiddenChatsScreen(
    state = HiddenChatsState(isLoading = false, hiddenChats = emptyList()),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun HiddenChatsScreenPopulatedPreview() {
  HiddenChatsScreen(
    state = HiddenChatsState(
      isLoading = false,
      hiddenChats = listOf(
        HiddenChatItem(threadId = 1L, recipientTitle = "Alice", unreadCount = 2),
        HiddenChatItem(threadId = 2L, recipientTitle = "Ops Group", unreadCount = 0)
      )
    ),
    onEvent = {}
  )
}

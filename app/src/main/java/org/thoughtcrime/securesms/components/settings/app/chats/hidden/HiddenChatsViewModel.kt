/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.chats.hidden

import android.content.Intent
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.signal.appsettings.chats.hidden.HiddenChatsEvent
import org.signal.appsettings.chats.hidden.HiddenChatsState
import org.signal.appsettings.routes.AppSettingsNavigationEvent
import org.signal.appsettings.routes.navigateBack
import org.signal.core.ui.compose.EventDrivenViewModel
import org.signal.core.util.logging.Log

class HiddenChatsViewModel(
  private val parentEventEmitter: (AppSettingsNavigationEvent) -> Unit,
  private val repository: HiddenChatsRepository = HiddenChatsRepository()
) : EventDrivenViewModel<HiddenChatsEvent>(TAG) {

  companion object {
    private val TAG = Log.tag(HiddenChatsViewModel::class)
  }

  private val _state = MutableStateFlow(HiddenChatsState())
  val state: StateFlow<HiddenChatsState> = _state.asStateFlow()

  private val _actions = Channel<Intent>(Channel.BUFFERED)
  val actions: Flow<Intent> = _actions.receiveAsFlow()

  init {
    viewModelScope.launch {
      refresh()
    }
  }

  override suspend fun processEvent(event: HiddenChatsEvent) {
    when (event) {
      HiddenChatsEvent.Refresh -> refresh()
      HiddenChatsEvent.NavigateBackClicked -> parentEventEmitter.navigateBack()
      is HiddenChatsEvent.OpenHiddenChatClicked -> openChat(event.threadId)
      is HiddenChatsEvent.UnhideChatClicked -> unhideChat(event.threadId)
      HiddenChatsEvent.AddHiddenChatClicked -> _state.update { it.copy(showAddChatDialog = true) }
      is HiddenChatsEvent.HideChatSelected -> hideChat(event.threadId)
      HiddenChatsEvent.DismissAddChatDialog -> _state.update { it.copy(showAddChatDialog = false) }
    }
  }

  private suspend fun refresh() {
    val (hidden, available) = repository.loadChats()
    _state.update {
      it.copy(
        isLoading = false,
        hiddenChats = hidden,
        availableChats = available
      )
    }
  }

  private suspend fun openChat(threadId: Long) {
    repository.buildConversationIntent(threadId)?.let { intent ->
      _actions.send(intent)
    }
  }

  private suspend fun hideChat(threadId: Long) {
    _state.update { it.copy(showAddChatDialog = false) }
    repository.hideThread(threadId)
    refresh()
  }

  private suspend fun unhideChat(threadId: Long) {
    repository.unhideThread(threadId)
    refresh()
  }
}

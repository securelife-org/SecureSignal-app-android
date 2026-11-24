/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.chats.hidden

sealed interface HiddenChatsEvent {
  data object Refresh : HiddenChatsEvent
  data object NavigateBackClicked : HiddenChatsEvent
  data class OpenHiddenChatClicked(val threadId: Long) : HiddenChatsEvent
  data class UnhideChatClicked(val threadId: Long) : HiddenChatsEvent
  data object AddHiddenChatClicked : HiddenChatsEvent
  data class HideChatSelected(val threadId: Long) : HiddenChatsEvent
  data object DismissAddChatDialog : HiddenChatsEvent
}

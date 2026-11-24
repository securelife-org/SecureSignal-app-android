/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.chats.hidden

data class HiddenChatItem(
  val threadId: Long,
  val recipientTitle: String,
  val unreadCount: Int = 0
)

data class HiddenChatsState(
  val isLoading: Boolean = true,
  val hiddenChats: List<HiddenChatItem> = emptyList(),
  val availableChats: List<HiddenChatItem> = emptyList(),
  val showAddChatDialog: Boolean = false
)

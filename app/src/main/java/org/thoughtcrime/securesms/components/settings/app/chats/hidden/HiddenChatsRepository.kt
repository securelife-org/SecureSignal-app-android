/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.settings.app.chats.hidden

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.withContext
import org.signal.appsettings.chats.hidden.HiddenChatItem
import org.signal.core.util.concurrent.SignalDispatchers
import org.thoughtcrime.securesms.conversation.ConversationIntents
import org.thoughtcrime.securesms.database.SignalDatabase
import org.thoughtcrime.securesms.dependencies.AppDependencies
import org.thoughtcrime.securesms.keyvalue.SignalStore

class HiddenChatsRepository(
  private val context: Context = AppDependencies.application
) {

  suspend fun loadChats(): Pair<List<HiddenChatItem>, List<HiddenChatItem>> = withContext(SignalDispatchers.IO) {
    val hiddenIds = SignalStore.settings.hiddenThreadIds
    val hidden = SignalDatabase.threads.getHiddenConversationList(hiddenIds).map { thread ->
      HiddenChatItem(
        threadId = thread.threadId,
        recipientTitle = thread.recipient.getDisplayName(context),
        unreadCount = thread.unreadCount
      )
    }
    val available = SignalDatabase.threads.getEligibleThreadsForHiding(hiddenIds).map { thread ->
      HiddenChatItem(
        threadId = thread.threadId,
        recipientTitle = thread.recipient.getDisplayName(context),
        unreadCount = thread.unreadCount
      )
    }
    hidden to available
  }

  suspend fun hideThread(threadId: Long) = withContext(SignalDispatchers.IO) {
    SignalStore.settings.hideThread(threadId)
    AppDependencies.databaseObserver.notifyConversationListListeners()
    AppDependencies.messageNotifier.clearThreadNotifications(context, threadId)
  }

  suspend fun unhideThread(threadId: Long) = withContext(SignalDispatchers.IO) {
    SignalStore.settings.unhideThread(threadId)
    AppDependencies.databaseObserver.notifyConversationListListeners()
    AppDependencies.messageNotifier.updateNotification(context)
  }

  suspend fun buildConversationIntent(threadId: Long): Intent? = withContext(SignalDispatchers.IO) {
    val recipientId = SignalDatabase.threads.getRecipientIdForThreadId(threadId) ?: return@withContext null
    ConversationIntents.createBuilderSync(context, recipientId, threadId).build()
  }
}

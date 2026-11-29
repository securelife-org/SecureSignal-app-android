package org.thoughtcrime.securesms.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Process
import org.thoughtcrime.securesms.keyvalue.SignalStore
import org.thoughtcrime.securesms.messages.IncomingMessageObserver
import org.thoughtcrime.securesms.service.KeyCachingService
import java.io.File
import java.security.MessageDigest
import kotlin.system.exitProcess

/**
 * Handles duress PIN verification and silent local data wipe.
 */
object DuressWipeHelper {
  private const val SALT = "SecureSignal.Duress.v1:"

  @JvmStatic
  fun hashPin(pin: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
      .digest((SALT + pin).toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
  }

  @JvmStatic
  fun matchesDuressPin(candidate: String): Boolean {
    val stored = SignalStore.settings.duressPinHash
    if (stored.isNullOrEmpty() || candidate.isEmpty()) return false
    return MessageDigest.isEqual(
      hashPin(candidate).toByteArray(Charsets.UTF_8),
      stored.toByteArray(Charsets.UTF_8)
    )
  }

  @JvmStatic
  fun wipeAppAndExit(context: Context) {
    val appContext = context.applicationContext
    try {
      androidx.core.app.NotificationManagerCompat.from(appContext).cancelAll()
    } catch (_: Throwable) {
    }
    try {
      appContext.stopService(Intent(appContext, IncomingMessageObserver.ForegroundService::class.java))
      appContext.stopService(Intent(appContext, IncomingMessageObserver.BackgroundService::class.java))
    } catch (_: Throwable) {
    }
    try {
      val lockIntent = Intent(appContext, KeyCachingService::class.java).apply {
        action = KeyCachingService.CLEAR_KEY_ACTION
      }
      appContext.startService(lockIntent)
    } catch (_: Throwable) {
    }
    if (context is Activity) {
      runCatching { context.finishAffinity() }
    }

    Thread {
      try {
        val dataDir = appContext.filesDir.parentFile
        listOf(
          "databases",
          "files",
          "cache",
          "code_cache",
          "shared_prefs",
          "app_parts",
          "app_media",
          "app_blobs",
          "no_backup"
        ).forEach { dirName ->
          dataDir?.let { File(it, dirName).deleteRecursively() }
        }
        appContext.cacheDir.deleteRecursively()
        appContext.filesDir.deleteRecursively()
      } catch (_: Throwable) {
      } finally {
        Process.killProcess(Process.myPid())
        exitProcess(0)
      }
    }.start()
  }
}

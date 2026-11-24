package org.thoughtcrime.securesms.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import org.signal.core.util.logging.Log
import org.thoughtcrime.securesms.R
import java.io.File

class SelfUpdateReplacedReceiver : BroadcastReceiver() {
  companion object {
    private val TAG = Log.tag(SelfUpdateReplacedReceiver::class.java)
    const val CHANNEL_ID = "self_update_complete"
    const val NOTIFICATION_ID = 94821

    fun cancelUpdatedNotification(context: Context) {
      try {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(NOTIFICATION_ID)
      } catch (_: Throwable) {
      }
    }

    fun relaunchOrNotify(context: Context) {
      val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
      } ?: return

      // Post a silent tap-to-open fallback notification (auto-cancelled as soon as MainActivity opens)
      try {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        if (nm != null) {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "App Updates", NotificationManager.IMPORTANCE_HIGH).apply {
              enableVibration(false)
              setVibrationPattern(longArrayOf(0))
              setSound(null, null)
            }
            nm.createNotificationChannel(ch)
          }
          val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
          val pi = PendingIntent.getActivity(context, NOTIFICATION_ID, launchIntent, flags)
          val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("SecureSignal updated")
            .setContentText("Tap to open and see what's new")
            .setAutoCancel(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .build()
          nm.notify(NOTIFICATION_ID, notif)
        }
      } catch (e: Throwable) {
        Log.w(TAG, "Unable to post update-complete notification", e)
      }

      // Attempt immediate auto-relaunch into MainActivity
      try {
        context.startActivity(launchIntent)
      } catch (e: Throwable) {
        Log.w(TAG, "Background relaunch restricted by OS; fallback notification posted", e)
      }
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
    Log.i(TAG, "MY_PACKAGE_REPLACED received; cleaning cache and relaunching SecureSignal")
    File(context.cacheDir, "updates").deleteRecursively()
    relaunchOrNotify(context)
  }
}

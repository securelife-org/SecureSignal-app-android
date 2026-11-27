package org.thoughtcrime.securesms.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.widget.Toast
import org.signal.core.util.logging.Log
import java.io.File

class SelfUpdateInstallReceiver : BroadcastReceiver() {
  companion object {
    private val TAG = Log.tag(SelfUpdateInstallReceiver::class.java)
    const val ACTION_INSTALL_RESULT = "org.thoughtcrime.securesms.securesignal.SELF_UPDATE_INSTALL_RESULT"
  }

  override fun onReceive(context: Context, intent: Intent) {
    val expected = SelfUpdateManager.expectedSessionToken
    val actual = intent.getStringExtra(SelfUpdateManager.EXTRA_SESSION_TOKEN)
    if (expected.isNullOrEmpty() || actual != expected) {
      Log.w(TAG, "Ignoring unverified install callback broadcast")
      return
    }

    val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
    val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)

    when (status) {
      PackageInstaller.STATUS_PENDING_USER_ACTION -> {
        val confirmIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
          @Suppress("DEPRECATION")
          intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
        if (confirmIntent != null) {
          confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          context.startActivity(confirmIntent)
        } else {
          SelfUpdateManager.onInstallAbortedOrFailed(context, null)
        }
      }
      PackageInstaller.STATUS_SUCCESS -> {
        Log.i(TAG, "Self-update installed successfully")
        SelfUpdateManager.onInstallSucceeded()
        File(context.cacheDir, "updates").deleteRecursively()
        SelfUpdateReplacedReceiver.relaunchOrNotify(context)
      }
      PackageInstaller.STATUS_FAILURE_ABORTED -> {
        Log.i(TAG, "Self-update aborted by user")
        SelfUpdateManager.onInstallAbortedOrFailed(context, null)
      }
      else -> {
        Log.w(TAG, "Self-update PackageInstaller failed: status=$status msg=$message")
        SelfUpdateManager.onInstallAbortedOrFailed(context, message ?: "error $status")
        Toast.makeText(context, "Update failed: ${message ?: "error $status"}", Toast.LENGTH_LONG).show()
      }
    }
  }
}

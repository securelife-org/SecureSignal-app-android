package org.thoughtcrime.securesms.util

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.signal.core.util.ThreadUtil
import org.signal.core.util.concurrent.SignalExecutors
import org.thoughtcrime.securesms.BuildConfig
import org.thoughtcrime.securesms.keyvalue.SignalStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a 100% local, privacy-safe diagnostic report (never uploaded anywhere)
 * that can be copied or shared directly to diagnose device-specific issues.
 */
object LocalDebugReportGenerator {

  @JvmStatic
  fun showDialog(activity: Activity) {
    Toast.makeText(activity, "Generating local debug report…", Toast.LENGTH_SHORT).show()
    val appCtx = activity.applicationContext
    SignalExecutors.BOUNDED.execute {
      val report = buildReport(appCtx)
      ThreadUtil.runOnMain {
        if (activity.isFinishing || activity.isDestroyed) return@runOnMain
        val pad = (16 * activity.resources.displayMetrics.density).toInt()
        val textView = TextView(activity).apply {
          text = report
          textSize = 11.5f
          typeface = android.graphics.Typeface.MONOSPACE
          setTextIsSelectable(true)
          setPadding(pad, pad, pad, pad)
        }
        val scroll = ScrollView(activity).apply {
          addView(textView)
        }
        MaterialAlertDialogBuilder(activity)
          .setTitle("Local Debug Report")
          .setView(scroll)
          .setPositiveButton("Share") { _, _ ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, "SecureSignal Debug Report (${Build.MODEL})")
              putExtra(Intent.EXTRA_TEXT, report)
            }
            activity.startActivity(Intent.createChooser(shareIntent, "Share debug report"))
          }
          .setNeutralButton("Copy") { _, _ ->
            val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("SecureSignal Debug Report", report))
            Toast.makeText(activity, "Debug report copied to clipboard", Toast.LENGTH_SHORT).show()
          }
          .setNegativeButton(android.R.string.cancel, null)
          .show()
      }
    }
  }

  private fun buildReport(context: Context): String {
    val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(Date())
    val canInstall = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      runCatching { context.packageManager.canRequestPackageInstalls() }.getOrNull()?.toString() ?: "error"
    } else {
      "n/a (<API 26)"
    }
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val ignoringBattery = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && pm != null) {
      runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrNull()?.toString() ?: "error"
    } else {
      "n/a"
    }

    val cachedApk = File(File(context.cacheDir, "updates"), "release.apk")
    val cachedInfo = if (cachedApk.exists()) {
      "exists=true size=${cachedApk.length()} bytes readable=${cachedApk.canRead()}"
    } else {
      "exists=false"
    }

    return buildString {
      appendLine("=== SecureSignal Local Debug Report ===")
      appendLine("Generated: $ts")
      appendLine("App: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})")
      appendLine("Package: ${context.packageName}")
      appendLine()
      appendLine("--- Device ---")
      appendLine("Manufacturer: ${Build.MANUFACTURER}")
      appendLine("Brand / Model: ${Build.BRAND} / ${Build.MODEL} (${Build.DEVICE})")
      appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
      appendLine("Fingerprint: ${Build.FINGERPRINT}")
      appendLine("ABIs: ${Build.SUPPORTED_ABIS.joinToString(", ")}")
      appendLine()
      appendLine("--- Permissions & Background ---")
      appendLine("canRequestPackageInstalls: $canInstall")
      appendLine("isIgnoringBatteryOptimizations: $ignoringBattery")
      appendLine("isRegistered: ${runCatching { SignalStore.account.isRegistered }.getOrNull()}")
      appendLine("fcmEnabled: ${runCatching { SignalStore.account.fcmEnabled }.getOrNull()}")
      appendLine("forceWebsocketMode: ${runCatching { SignalStore.settings.shouldStayConnectedInBackground() }.getOrNull()}")
      appendLine("universalExpireTimer: ${runCatching { SignalStore.settings.universalExpireTimer }.getOrNull()}s")
      appendLine("preferSystemEmoji: ${runCatching { SignalStore.settings.isPreferSystemEmoji }.getOrNull()}")
      appendLine("emojiSearchHasData: ${runCatching { org.thoughtcrime.securesms.database.SignalDatabase.emojiSearch.hasSearchIndexData() }.getOrNull()}")
      appendLine()
      appendLine("--- Auto-Updater State ---")
      appendLine("uiState: ${SelfUpdateManager.uiState.value}")
      appendLine("bannerDismissed: ${SelfUpdateManager.bannerDismissed.value}")
      appendLine("cachedApk: $cachedInfo")
      appendLine()
      appendLine("--- Updater Event Trace ---")
      val trace = SelfUpdateManager.getDebugTrace()
      if (trace.isEmpty()) {
        appendLine("(no updater events recorded in this session)")
      } else {
        trace.forEach { appendLine(it) }
      }
    }
  }
}

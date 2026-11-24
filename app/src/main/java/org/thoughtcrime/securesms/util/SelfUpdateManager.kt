package org.thoughtcrime.securesms.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.signal.core.util.ThreadUtil
import org.signal.core.util.concurrent.SignalExecutors
import org.signal.core.util.logging.Log
import org.thoughtcrime.securesms.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

object SelfUpdateManager {
  private val TAG = Log.tag(SelfUpdateManager::class.java)
  private val startupChecked = AtomicBoolean(false)

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val sha256: String,
    val apkUrl: String
  )

  @JvmStatic
  fun checkOnStartup(activity: Activity) {
    if (!startupChecked.compareAndSet(false, true)) return
    SignalExecutors.UNBOUNDED.execute {
      val info = fetchUpdateInfo() ?: return@execute
      if (info.versionCode > BuildConfig.VERSION_CODE) {
        ThreadUtil.runOnMain {
          if (!activity.isFinishing && !activity.isDestroyed) {
            showUpdateDialog(activity, info, mandatory = true)
          }
        }
      }
    }
  }

  @JvmStatic
  fun checkManually(context: Context) {
    val activity = context as? Activity
    Toast.makeText(context, "Checking for updates…", Toast.LENGTH_SHORT).show()
    SignalExecutors.UNBOUNDED.execute {
      val info = fetchUpdateInfo()
      ThreadUtil.runOnMain {
        if (info == null) {
          Toast.makeText(context, "Unable to reach update server.", Toast.LENGTH_SHORT).show()
        } else if (info.versionCode > BuildConfig.VERSION_CODE) {
          if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
            showUpdateDialog(activity, info, mandatory = false)
          }
        } else {
          Toast.makeText(context, "You are on the latest version (${BuildConfig.VERSION_NAME}).", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  private fun fetchUpdateInfo(): UpdateInfo? {
    return try {
      val baseUrl = BuildConfig.SELF_UPDATE_BASE_URL.trimEnd('/')
      if (baseUrl.isEmpty()) return null
      val request = Request.Builder()
        .url("$baseUrl/latest.json")
        .header("Cache-Control", "no-cache")
        .build()
      httpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          Log.w(TAG, "Update check HTTP ${response.code}")
          return null
        }
        val body = response.body?.string() ?: return null
        val json = JSONObject(body)
        val versionCode = json.getInt("versionCode")
        val versionName = json.getString("versionName")
        val sha256 = json.getString("sha256").trim().lowercase()
        val apkUrl = json.optString("apkUrl", "$baseUrl/release.apk").ifBlank { "$baseUrl/release.apk" }
        UpdateInfo(versionCode, versionName, sha256, apkUrl)
      }
    } catch (e: Throwable) {
      Log.w(TAG, "Update check failed (failing open)", e)
      null
    }
  }

  private fun showUpdateDialog(activity: Activity, info: UpdateInfo, mandatory: Boolean) {
    val pad = (20 * activity.resources.displayMetrics.density).toInt()
    val container = LinearLayout(activity).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(pad, pad / 2, pad, pad / 2)
    }
    val statusText = TextView(activity).apply {
      text = "A new version (${info.versionName}) is available."
    }
    val progressBar = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).apply {
      max = 100
      progress = 0
      visibility = android.view.View.GONE
    }
    container.addView(statusText)
    container.addView(progressBar)

    val builder = MaterialAlertDialogBuilder(activity)
      .setTitle("Update available")
      .setView(container)
      .setCancelable(!mandatory)
      .setPositiveButton("Download & Install", null)

    if (!mandatory) {
      builder.setNegativeButton(android.R.string.cancel, null)
    }

    val dialog = builder.create()
    dialog.setCanceledOnTouchOutside(!mandatory)
    dialog.show()

    val positiveButton = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
    positiveButton.setOnClickListener {
      positiveButton.isEnabled = false
      progressBar.visibility = android.view.View.VISIBLE
      progressBar.progress = 0
      statusText.text = "Downloading update… 0%"

      SignalExecutors.UNBOUNDED.execute {
        try {
          val apkFile = downloadAndVerify(activity, info) { pct ->
            ThreadUtil.runOnMain {
              progressBar.progress = pct
              statusText.text = "Downloading update… $pct%"
            }
          }
          ThreadUtil.runOnMain {
            statusText.text = "Verified SHA-256. Launching installer…"
            positiveButton.isEnabled = true
            positiveButton.text = "Install"
            launchInstaller(activity, apkFile)
          }
        } catch (e: Throwable) {
          Log.w(TAG, "Update download/verify failed", e)
          ThreadUtil.runOnMain {
            progressBar.visibility = android.view.View.GONE
            statusText.text = "Update failed: ${e.message ?: "network or checksum error"}"
            positiveButton.isEnabled = true
            positiveButton.text = "Retry"
          }
        }
      }
    }
  }

  private fun downloadAndVerify(context: Context, info: UpdateInfo, onProgress: (Int) -> Unit): File {
    val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
    val tempFile = File(updatesDir, "release.apk.tmp")
    val finalFile = File(updatesDir, "release.apk")
    if (tempFile.exists()) tempFile.delete()

    val request = Request.Builder()
      .url(info.apkUrl)
      .header("Cache-Control", "no-cache")
      .build()

    val digest = MessageDigest.getInstance("SHA-256")
    httpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) throw java.io.IOException("HTTP ${response.code}")
      val body = response.body ?: throw java.io.IOException("Empty response")
      val total = body.contentLength()
      var downloaded = 0L
      var lastPct = -1

      body.byteStream().use { input ->
        FileOutputStream(tempFile).use { output ->
          val buffer = ByteArray(16 * 1024)
          while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            output.write(buffer, 0, read)
            digest.update(buffer, 0, read)
            downloaded += read
            if (total > 0) {
              val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
              if (pct != lastPct) {
                lastPct = pct
                onProgress(pct)
              }
            }
          }
        }
      }
    }

    val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
    if (!actualSha256.equals(info.sha256, ignoreCase = true)) {
      tempFile.delete()
      throw SecurityException("SHA-256 mismatch")
    }

    if (finalFile.exists()) finalFile.delete()
    if (!tempFile.renameTo(finalFile)) {
      tempFile.copyTo(finalFile, overwrite = true)
      tempFile.delete()
    }
    return finalFile
  }

  private fun launchInstaller(context: Context, apkFile: File) {
    val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", apkFile)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, "application/vnd.android.package-archive")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  }
}

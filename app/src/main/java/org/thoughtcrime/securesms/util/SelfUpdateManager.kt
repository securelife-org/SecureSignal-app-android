package org.thoughtcrime.securesms.util

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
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
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

object SelfUpdateManager {
  private val TAG = Log.tag(SelfUpdateManager::class.java)
  private const val PREFS_NAME = "self_update_prefs"
  private const val KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code"
  private const val KEY_PENDING_CHANGELOG_VERSION = "pending_changelog_version"
  private const val KEY_PENDING_CHANGELOG_TEXT = "pending_changelog_text"

  private val startupChecked = AtomicBoolean(false)
  private val downloadLock = Any()

  @Volatile
  private var activeDownloadSha: String? = null

  @Volatile
  private var lastProgress: DownloadProgress? = null

  private val progressListeners = CopyOnWriteArrayList<DownloadListener>()

  data class DownloadProgress(
    val percent: Int,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val speedBytesPerSec: Long
  )

  interface DownloadListener {
    fun onProgress(progress: DownloadProgress)
    fun onComplete(apkFile: File)
    fun onError(error: Throwable)
  }

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(120, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val sha256: String,
    val apkUrl: String,
    val changelog: List<String>
  )

  @JvmStatic
  fun checkOnStartup(activity: Activity) {
    SelfUpdateReplacedReceiver.cancelUpdatedNotification(activity)
    showChangelogIfUpdated(activity)

    if (!startupChecked.compareAndSet(false, true)) return
    val appCtx = activity.applicationContext
    SignalExecutors.UNBOUNDED.execute {
      val info = fetchUpdateInfo() ?: return@execute
      if (info.versionCode <= BuildConfig.VERSION_CODE) {
        File(appCtx.cacheDir, "updates").deleteRecursively()
        return@execute
      }

      // Silently pre-download in the background (shared single-flight; no duplicate downloads)
      startOrAttachDownload(appCtx, info, object : DownloadListener {
        override fun onProgress(progress: DownloadProgress) = Unit
        override fun onComplete(apkFile: File) {
          ThreadUtil.runOnMain {
            if (!activity.isFinishing && !activity.isDestroyed) {
              showReadyToInstallDialog(activity, info, apkFile, mandatory = false)
            }
          }
        }
        override fun onError(error: Throwable) {
          Log.w(TAG, "Silent pre-download failed; falling back to interactive dialog", error)
          ThreadUtil.runOnMain {
            if (!activity.isFinishing && !activity.isDestroyed) {
              showDownloadDialog(activity, info, mandatory = false, autoStart = false)
            }
          }
        }
      })
    }
  }

  private fun showChangelogIfUpdated(activity: Activity) {
    val prefs = activity.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val lastSeen = prefs.getInt(KEY_LAST_SEEN_VERSION_CODE, 0)
    val current = BuildConfig.VERSION_CODE

    if (lastSeen == 0) {
      prefs.edit().putInt(KEY_LAST_SEEN_VERSION_CODE, current).apply()
      return
    }

    if (current > lastSeen) {
      val pendingVersion = prefs.getInt(KEY_PENDING_CHANGELOG_VERSION, 0)
      val pendingText = if (pendingVersion == current) {
        prefs.getString(KEY_PENDING_CHANGELOG_TEXT, null)
      } else {
        null
      }

      prefs.edit()
        .putInt(KEY_LAST_SEEN_VERSION_CODE, current)
        .remove(KEY_PENDING_CHANGELOG_VERSION)
        .remove(KEY_PENDING_CHANGELOG_TEXT)
        .apply()

      val body = if (!pendingText.isNullOrBlank()) {
        pendingText
      } else {
        "• Updated to SecureSignal v${BuildConfig.VERSION_NAME} (build $current)\n• Performance, UI, and security improvements"
      }

      ThreadUtil.runOnMain {
        if (!activity.isFinishing && !activity.isDestroyed) {
          MaterialAlertDialogBuilder(activity)
            .setTitle("What's new in v${BuildConfig.VERSION_NAME}")
            .setMessage(body)
            .setPositiveButton("Got it", null)
            .show()
        }
      }
    }
  }

  private fun savePendingChangelog(context: Context, info: UpdateInfo) {
    if (info.changelog.isEmpty()) return
    val formatted = info.changelog.joinToString("\n") { line ->
      val trimmed = line.trim()
      if (trimmed.startsWith("•") || trimmed.startsWith("-")) trimmed else "• $trimmed"
    }
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putInt(KEY_PENDING_CHANGELOG_VERSION, info.versionCode)
      .putString(KEY_PENDING_CHANGELOG_TEXT, formatted)
      .apply()
  }

  @JvmStatic
  fun checkManually(context: Context) {
    val activity = context as? Activity
    val appCtx = context.applicationContext
    Toast.makeText(context, "Checking for updates…", Toast.LENGTH_SHORT).show()
    SignalExecutors.UNBOUNDED.execute {
      val info = fetchUpdateInfo()
      if (info == null) {
        ThreadUtil.runOnMain {
          Toast.makeText(context, "Unable to reach update server.", Toast.LENGTH_SHORT).show()
        }
        return@execute
      }
      if (info.versionCode <= BuildConfig.VERSION_CODE) {
        File(appCtx.cacheDir, "updates").deleteRecursively()
        ThreadUtil.runOnMain {
          Toast.makeText(context, "You are on the latest version (${BuildConfig.VERSION_NAME}).", Toast.LENGTH_SHORT).show()
        }
        return@execute
      }

      val cached = getVerifiedCachedApk(appCtx, info.sha256)
      val alreadyDownloading = activeDownloadSha.equals(info.sha256, ignoreCase = true)
      ThreadUtil.runOnMain {
        if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
          if (cached != null) {
            showReadyToInstallDialog(activity, info, cached, mandatory = false)
          } else {
            showDownloadDialog(activity, info, mandatory = false, autoStart = alreadyDownloading)
          }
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
        val changelog = mutableListOf<String>()
        val arr = json.optJSONArray("changelog")
        if (arr != null) {
          for (i in 0 until arr.length()) {
            val item = arr.optString(i, "").trim()
            if (item.isNotEmpty()) changelog.add(item)
          }
        }
        UpdateInfo(versionCode, versionName, sha256, apkUrl, changelog)
      }
    } catch (e: Throwable) {
      Log.w(TAG, "Update check failed (failing open)", e)
      null
    }
  }

  private fun formatChangelogMessage(header: String, changelog: List<String>): String {
    if (changelog.isEmpty()) return header
    val bullets = changelog.joinToString("\n") { line ->
      val trimmed = line.trim()
      if (trimmed.startsWith("•") || trimmed.startsWith("-")) trimmed else "• $trimmed"
    }
    return "$header\n\nWhat's new:\n$bullets"
  }

  private fun showReadyToInstallDialog(activity: Activity, info: UpdateInfo, apkFile: File, mandatory: Boolean) {
    val msg = formatChangelogMessage(
      "SecureSignal v${info.versionName} is downloaded and verified.",
      info.changelog
    )
    val builder = MaterialAlertDialogBuilder(activity)
      .setTitle("Update ready")
      .setMessage(msg)
      .setCancelable(!mandatory)
      .setPositiveButton("Update now", null)

    if (!mandatory) {
      builder.setNegativeButton(android.R.string.cancel, null)
    }

    val dialog = builder.create()
    dialog.setCanceledOnTouchOutside(!mandatory)
    dialog.show()

    val btn = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
    btn.setOnClickListener {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.packageManager.canRequestPackageInstalls()) {
        Toast.makeText(activity, "Allow SecureSignal to install updates, then tap Update now", Toast.LENGTH_LONG).show()
        val permIntent = Intent(
          Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
          Uri.parse("package:${activity.packageName}")
        )
        activity.startActivity(permIntent)
        return@setOnClickListener
      }

      savePendingChangelog(activity.applicationContext, info)
      btn.isEnabled = false
      btn.text = "Installing…"
      SignalExecutors.UNBOUNDED.execute {
        try {
          installViaPackageInstaller(activity.applicationContext, apkFile)
          ThreadUtil.runOnMain {
            btn.isEnabled = true
            btn.text = "Update now"
          }
        } catch (e: Throwable) {
          Log.w(TAG, "PackageInstaller failed; falling back to ACTION_VIEW", e)
          ThreadUtil.runOnMain {
            btn.isEnabled = true
            btn.text = "Update now"
            launchFallbackInstaller(activity, apkFile)
          }
        }
      }
    }
  }

  private fun formatProgressText(p: DownloadProgress): String {
    val dlMb = p.downloadedBytes / (1024.0 * 1024.0)
    val totalMb = p.totalBytes / (1024.0 * 1024.0)
    val speedStr = if (p.speedBytesPerSec >= 1024 * 1024) {
      String.format("%.1f MB/s", p.speedBytesPerSec / (1024.0 * 1024.0))
    } else if (p.speedBytesPerSec > 0) {
      String.format("%d KB/s", p.speedBytesPerSec / 1024)
    } else {
      "…"
    }
    return if (p.totalBytes > 0) {
      String.format("Downloading update… %d%% (%.1f / %.1f MB • %s)", p.percent, dlMb, totalMb, speedStr)
    } else {
      String.format("Downloading update… %.1f MB (%s)", dlMb, speedStr)
    }
  }

  private fun showDownloadDialog(activity: Activity, info: UpdateInfo, mandatory: Boolean, autoStart: Boolean) {
    val pad = (20 * activity.resources.displayMetrics.density).toInt()
    val container = LinearLayout(activity).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(pad, pad / 2, pad, pad / 2)
    }
    val statusText = TextView(activity).apply {
      text = formatChangelogMessage("A new version (v${info.versionName}) is available.", info.changelog)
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
    var activeListener: DownloadListener? = null

    dialog.setOnDismissListener {
      activeListener?.let { progressListeners.remove(it) }
    }

    fun attachDownload() {
      positiveButton.isEnabled = false
      progressBar.visibility = android.view.View.VISIBLE
      val initial = lastProgress
      if (initial != null && activeDownloadSha.equals(info.sha256, ignoreCase = true)) {
        progressBar.progress = initial.percent
        statusText.text = formatProgressText(initial)
      } else {
        progressBar.progress = 0
        statusText.text = "Downloading update… 0%"
      }

      val listener = object : DownloadListener {
        override fun onProgress(progress: DownloadProgress) {
          ThreadUtil.runOnMain {
            if (dialog.isShowing) {
              progressBar.progress = progress.percent
              statusText.text = formatProgressText(progress)
            }
          }
        }
        override fun onComplete(apkFile: File) {
          ThreadUtil.runOnMain {
            if (dialog.isShowing) dialog.dismiss()
            if (!activity.isFinishing && !activity.isDestroyed) {
              showReadyToInstallDialog(activity, info, apkFile, mandatory)
            }
          }
        }
        override fun onError(error: Throwable) {
          Log.w(TAG, "Update download/verify failed", error)
          ThreadUtil.runOnMain {
            if (dialog.isShowing) {
              progressBar.visibility = android.view.View.GONE
              statusText.text = "Update failed: ${error.message ?: "network or checksum error"}"
              positiveButton.isEnabled = true
              positiveButton.text = "Retry"
            }
          }
        }
      }
      activeListener = listener
      startOrAttachDownload(activity.applicationContext, info, listener)
    }

    positiveButton.setOnClickListener { attachDownload() }
    if (autoStart) {
      attachDownload()
    }
  }

  private fun startOrAttachDownload(context: Context, info: UpdateInfo, listener: DownloadListener) {
    val cached = getVerifiedCachedApk(context, info.sha256)
    if (cached != null) {
      listener.onComplete(cached)
      return
    }

    val shouldStartNew: Boolean
    synchronized(downloadLock) {
      progressListeners.add(listener)
      if (activeDownloadSha.equals(info.sha256, ignoreCase = true)) {
        shouldStartNew = false
        lastProgress?.let { listener.onProgress(it) }
      } else {
        activeDownloadSha = info.sha256
        lastProgress = null
        shouldStartNew = true
      }
    }

    if (!shouldStartNew) return

    SignalExecutors.UNBOUNDED.execute {
      try {
        val apkFile = downloadAndVerifyApk(context, info) { progress ->
          lastProgress = progress
          for (l in progressListeners) {
            l.onProgress(progress)
          }
        }
        val listeners: List<DownloadListener>
        synchronized(downloadLock) {
          activeDownloadSha = null
          lastProgress = null
          listeners = ArrayList(progressListeners)
          progressListeners.clear()
        }
        for (l in listeners) {
          l.onComplete(apkFile)
        }
      } catch (e: Throwable) {
        val listeners: List<DownloadListener>
        synchronized(downloadLock) {
          activeDownloadSha = null
          lastProgress = null
          listeners = ArrayList(progressListeners)
          progressListeners.clear()
        }
        for (l in listeners) {
          l.onError(e)
        }
      }
    }
  }

  private fun getVerifiedCachedApk(context: Context, expectedSha256: String): File? {
    val file = File(File(context.cacheDir, "updates"), "release.apk")
    if (!file.exists() || file.length() == 0L) return null
    val digest = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).use { input ->
      val buf = ByteArray(256 * 1024)
      while (true) {
        val r = input.read(buf)
        if (r == -1) break
        digest.update(buf, 0, r)
      }
    }
    val actual = digest.digest().joinToString("") { "%02x".format(it) }
    return if (actual.equals(expectedSha256, ignoreCase = true)) file else null
  }

  private fun downloadAndVerifyApk(context: Context, info: UpdateInfo, onProgress: (DownloadProgress) -> Unit): File {
    getVerifiedCachedApk(context, info.sha256)?.let { return it }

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
      val startMs = SystemClock.elapsedRealtime()
      var lastEmitMs = 0L

      body.byteStream().use { input ->
        FileOutputStream(tempFile).use { output ->
          val buffer = ByteArray(256 * 1024)
          while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            output.write(buffer, 0, read)
            digest.update(buffer, 0, read)
            downloaded += read
            val now = SystemClock.elapsedRealtime()
            if (now - lastEmitMs >= 250 || (total > 0 && downloaded >= total)) {
              lastEmitMs = now
              val elapsedSec = ((now - startMs).coerceAtLeast(1L)) / 1000.0
              val speed = (downloaded / elapsedSec).toLong()
              val pct = if (total > 0) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0
              onProgress(DownloadProgress(pct, downloaded, total, speed))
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

  private fun installViaPackageInstaller(context: Context, apkFile: File) {
    val installer = context.packageManager.packageInstaller
    val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
      setAppPackageName(context.packageName)
      setSize(apkFile.length())
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
      }
    }

    val sessionId = installer.createSession(params)
    installer.openSession(sessionId).use { session ->
      session.openWrite("release.apk", 0, apkFile.length()).use { out ->
        FileInputStream(apkFile).use { input ->
          val buf = ByteArray(256 * 1024)
          while (true) {
            val r = input.read(buf)
            if (r == -1) break
            out.write(buf, 0, r)
          }
        }
        session.fsync(out)
      }

      val callbackIntent = Intent(context, SelfUpdateInstallReceiver::class.java).apply {
        action = SelfUpdateInstallReceiver.ACTION_INSTALL_RESULT
      }
      val flags = PendingIntent.FLAG_UPDATE_CURRENT or
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
      val pendingIntent = PendingIntent.getBroadcast(context, sessionId, callbackIntent, flags)
      session.commit(pendingIntent.intentSender)
    }
  }

  private fun launchFallbackInstaller(context: Context, apkFile: File) {
    val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", apkFile)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, "application/vnd.android.package-archive")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  }
}

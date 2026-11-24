package org.thoughtcrime.securesms.util

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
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
    val appCtx = activity.applicationContext
    SignalExecutors.UNBOUNDED.execute {
      val info = fetchUpdateInfo() ?: return@execute
      if (info.versionCode <= BuildConfig.VERSION_CODE) {
        // Already up-to-date: clean up any cached update APK
        File(appCtx.cacheDir, "updates").deleteRecursively()
        return@execute
      }

      // Silently pre-download and verify in the background before prompting the user
      try {
        val apkFile = ensureVerifiedApk(appCtx, info) {}
        ThreadUtil.runOnMain {
          if (!activity.isFinishing && !activity.isDestroyed) {
            showReadyToInstallDialog(activity, info, apkFile, mandatory = true)
          }
        }
      } catch (e: Throwable) {
        Log.w(TAG, "Silent pre-download failed; falling back to interactive dialog", e)
        ThreadUtil.runOnMain {
          if (!activity.isFinishing && !activity.isDestroyed) {
            showDownloadDialog(activity, info, mandatory = true)
          }
        }
      }
    }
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
      ThreadUtil.runOnMain {
        if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
          if (cached != null) {
            showReadyToInstallDialog(activity, info, cached, mandatory = false)
          } else {
            showDownloadDialog(activity, info, mandatory = false)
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
        UpdateInfo(versionCode, versionName, sha256, apkUrl)
      }
    } catch (e: Throwable) {
      Log.w(TAG, "Update check failed (failing open)", e)
      null
    }
  }

  private fun showReadyToInstallDialog(activity: Activity, info: UpdateInfo, apkFile: File, mandatory: Boolean) {
    val builder = MaterialAlertDialogBuilder(activity)
      .setTitle("Update ready")
      .setMessage("SecureSignal v${info.versionName} has been downloaded and verified.")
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

  private fun showDownloadDialog(activity: Activity, info: UpdateInfo, mandatory: Boolean) {
    val pad = (20 * activity.resources.displayMetrics.density).toInt()
    val container = LinearLayout(activity).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(pad, pad / 2, pad, pad / 2)
    }
    val statusText = TextView(activity).apply {
      text = "A new version (v${info.versionName}) is available."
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
          val apkFile = ensureVerifiedApk(activity.applicationContext, info) { pct ->
            ThreadUtil.runOnMain {
              progressBar.progress = pct
              statusText.text = "Downloading update… $pct%"
            }
          }
          ThreadUtil.runOnMain {
            dialog.dismiss()
            showReadyToInstallDialog(activity, info, apkFile, mandatory)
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

  private fun getVerifiedCachedApk(context: Context, expectedSha256: String): File? {
    val file = File(File(context.cacheDir, "updates"), "release.apk")
    if (!file.exists() || file.length() == 0L) return null
    val digest = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).use { input ->
      val buf = ByteArray(16 * 1024)
      while (true) {
        val r = input.read(buf)
        if (r == -1) break
        digest.update(buf, 0, r)
      }
    }
    val actual = digest.digest().joinToString("") { "%02x".format(it) }
    return if (actual.equals(expectedSha256, ignoreCase = true)) file else null
  }

  private fun ensureVerifiedApk(context: Context, info: UpdateInfo, onProgress: (Int) -> Unit): File {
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
          val buf = ByteArray(64 * 1024)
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

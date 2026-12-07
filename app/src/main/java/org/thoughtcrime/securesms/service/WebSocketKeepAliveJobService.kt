package org.thoughtcrime.securesms.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import org.signal.core.util.concurrent.SignalExecutors
import org.signal.core.util.logging.Log
import org.thoughtcrime.securesms.dependencies.AppDependencies
import org.thoughtcrime.securesms.jobs.MessageFetchJob
import org.thoughtcrime.securesms.keyvalue.SignalStore

/**
 * Lightweight persisted 15-minute JobScheduler watchdog that ensures IncomingMessageObserver
 * and its WebSocket ForegroundService recover automatically even if an OEM task manager
 * (e.g. Samsung One UI Freecess / Close All or ColorOS) killed the background process.
 */
class WebSocketKeepAliveJobService : JobService() {

  companion object {
    private val TAG = Log.tag(WebSocketKeepAliveJobService::class.java)
    private const val JOB_ID = 178022
    private const val INTERVAL_MS = 15 * 60 * 1000L

    @JvmStatic
    fun schedule(context: Context) {
      runCatching {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        val existing = scheduler.allPendingJobs.firstOrNull { it.id == JOB_ID }
        if (existing != null) {
          return
        }
        val component = ComponentName(context, WebSocketKeepAliveJobService::class.java)
        val jobInfo = JobInfo.Builder(JOB_ID, component)
          .setPeriodic(INTERVAL_MS)
          .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
          .setPersisted(true)
          .build()
        scheduler.schedule(jobInfo)
        Log.i(TAG, "Scheduled persisted 15-minute WebSocket keepalive watchdog job.")
      }.onFailure { e ->
        Log.w(TAG, "Unable to schedule WebSocket keepalive job", e)
      }
    }
  }

  override fun onStartJob(params: JobParameters?): Boolean {
    val registered = SignalStore.account.isRegistered && !SignalStore.account.isUnauthorizedReceived
    if (!registered) {
      return false
    }

    SignalExecutors.BOUNDED.execute {
      try {
        AppDependencies.incomingMessageObserver.notifyRegistrationStateChanged()
        AppDependencies.jobManager.add(MessageFetchJob())
      } catch (e: Exception) {
        Log.w(TAG, "Error during WebSocket keepalive check", e)
      } finally {
        jobFinished(params, false)
      }
    }
    return true
  }

  override fun onStopJob(params: JobParameters?): Boolean = true
}

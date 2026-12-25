package org.thoughtcrime.securesms.banner.banners

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.signal.core.ui.compose.DayNightPreviews
import org.signal.core.ui.compose.Previews
import org.signal.core.util.ServiceUtil
import org.thoughtcrime.securesms.banner.Banner
import org.thoughtcrime.securesms.banner.ui.compose.Action
import org.thoughtcrime.securesms.banner.ui.compose.DefaultBanner
import org.thoughtcrime.securesms.util.PowerManagerCompat
import java.util.concurrent.TimeUnit
import org.signal.core.ui.R as CoreUiR

class DozeBanner(private val context: Context) : Banner<Unit>() {

  companion object {
    private const val PREFS_NAME = "securesignal_doze_banner"
    private const val KEY_SNOOZED_AT = "snoozed_at_ms"
    private val SNOOZE_DURATION_MS = TimeUnit.DAYS.toMillis(3)
  }

  private fun isSnoozed(): Boolean {
    val snoozedAt = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getLong(KEY_SNOOZED_AT, 0L)
    return snoozedAt > 0L && (System.currentTimeMillis() - snoozedAt) < SNOOZE_DURATION_MS
  }

  override val enabled: Boolean
    get() = !ServiceUtil.getPowerManager(context).isIgnoringBatteryOptimizations(context.packageName) && !isSnoozed()

  override val dataFlow: Flow<Unit>
    get() = flowOf(Unit)

  private val enabledState = MutableStateFlow(enabled)

  override val stateUpdates: Flow<Unit>
    get() = enabledState.map { }

  @Composable
  override fun DisplayBanner(model: Unit, contentPadding: PaddingValues) {
    val batteryOptLauncher = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
      enabledState.value = enabled
    }

    Banner(
      contentPadding = contentPadding,
      onDismissListener = {
        snooze()
      },
      onOkListener = {
        runCatching {
          batteryOptLauncher.launch(
            PowerManagerCompat.buildRequestIgnoreBatteryOptimizationsIntent(context)
          )
        }
      }
    )
  }

  private fun snooze() {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putLong(KEY_SNOOZED_AT, System.currentTimeMillis())
      .apply()
    enabledState.value = false
  }
}

@Composable
private fun Banner(contentPadding: PaddingValues, onDismissListener: () -> Unit = {}, onOkListener: () -> Unit = {}) {
  DefaultBanner(
    title = "Keep calls & messages instant in background",
    body = "Tap Allow to set battery usage to Unrestricted so Android & Samsung One UI never put SecureSignal to sleep when closed.",
    onDismissListener = onDismissListener,
    actions = listOf(
      Action(android.R.string.ok) {
        onOkListener()
      },
      Action(CoreUiR.string.Banners__not_now) {
        onDismissListener()
      }
    ),
    paddingValues = contentPadding
  )
}

@DayNightPreviews
@Composable
private fun BannerPreview() {
  Previews.Preview {
    Banner(contentPadding = PaddingValues(0.dp))
  }
}

package org.thoughtcrime.securesms.main

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.signal.core.ui.compose.IosColors
import org.signal.core.ui.compose.SignalIcons
import org.thoughtcrime.securesms.util.SelfUpdateManager
import org.thoughtcrime.securesms.util.SelfUpdateManager.UpdateUiState

private fun Context.findActivity(): Activity? {
  var current: Context? = this
  while (current is ContextWrapper) {
    if (current is Activity) return current
    current = current.baseContext
  }
  return null
}

@Composable
fun SelfUpdateBannerPill(modifier: Modifier = Modifier) {
  val state by SelfUpdateManager.uiState.collectAsStateWithLifecycle()
  val dismissed by SelfUpdateManager.bannerDismissed.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val activity = LocalActivity.current ?: context.findActivity()

  val visible = !dismissed && state !is UpdateUiState.Idle && state !is UpdateUiState.Checking

  AnimatedVisibility(
    visible = visible,
    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    modifier = modifier
  ) {
    val isReady = state is UpdateUiState.ReadyToInstall
    val containerColor = if (isReady) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    } else {
      IosColors.groupedCardContainer()
    }
    val borderColor = if (isReady) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
      IosColors.hairlineDivider()
    }

    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable {
          if (activity != null) {
            SelfUpdateManager.onBannerOrRowClicked(activity)
          } else {
            SelfUpdateManager.checkManually(context)
          }
        },
      shape = RoundedCornerShape(14.dp),
      color = containerColor,
      border = BorderStroke(0.75.dp, borderColor),
      shadowElevation = 4.dp
    ) {
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            if (state is UpdateUiState.Verifying || state is UpdateUiState.Installing) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
              )
              Spacer(modifier = Modifier.width(10.dp))
            }

            Column {
              val title = when (val s = state) {
                is UpdateUiState.Downloading -> "Downloading update… ${SelfUpdateManager.formatProgressShort(s.progress)}"
                is UpdateUiState.Verifying -> "Verifying update…"
                is UpdateUiState.ReadyToInstall -> "Update ready (v${s.info.versionName}) • Tap to install"
                is UpdateUiState.Installing -> "Installing update…"
                is UpdateUiState.Failed -> "Update failed • Tap to retry"
                else -> ""
              }
              Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          if (state is UpdateUiState.ReadyToInstall || state is UpdateUiState.Failed) {
            IconButton(
              onClick = { SelfUpdateManager.dismissBanner() },
              modifier = Modifier.size(28.dp)
            ) {
              Icon(
                imageVector = SignalIcons.X.imageVector,
                contentDescription = "Dismiss",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }

        if (state is UpdateUiState.Downloading) {
          val p = (state as UpdateUiState.Downloading).progress
          Spacer(modifier = Modifier.height(6.dp))
          if (p.totalBytes > 0) {
            LinearProgressIndicator(
              progress = { (p.percent / 100f).coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = Color.Gray.copy(alpha = 0.25f)
            )
          } else {
            LinearProgressIndicator(
              modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = Color.Gray.copy(alpha = 0.25f)
            )
          }
        }
      }
    }
  }
}

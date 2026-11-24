package org.signal.core.ui.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.signal.core.ui.compose.theme.LocalOledBlackModeEnabled

object IosColors {
  @Composable
  fun groupedCardContainer(): Color {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    return if (isDark) Color(0xFF1C1C1E) else MaterialTheme.colorScheme.surface
  }

  @Composable
  fun hairlineDivider(): Color {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    return if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
  }

  @Composable
  fun secondaryFill(): Color {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    return if (isDark) Color(0xFF1C1C1E) else Color(0xFFEEEEF0)
  }

  @Composable
  fun switchInactiveTrack(): Color {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    return if (isDark) Color(0xFF39393D) else Color(0xFFE9E9EA)
  }

  @Composable
  fun sheetContainer(): Color {
    val isOled = LocalOledBlackModeEnabled.current
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    return when {
      isOled || isDark -> Color(0xFF1C1C1E)
      else -> MaterialTheme.colorScheme.surface
    }
  }
}

/**
 * Classic iOS-style pill toggle switch (51dp x 31dp with animated 27dp white thumb).
 */
@Composable
fun IosSwitch(
  checked: Boolean,
  onCheckedChange: ((Boolean) -> Unit)?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true
) {
  val trackColor by animateColorAsState(
    targetValue = if (checked) MaterialTheme.colorScheme.primary else IosColors.switchInactiveTrack(),
    animationSpec = tween(durationMillis = 180),
    label = "ios-switch-track"
  )
  val thumbOffset by animateDpAsState(
    targetValue = if (checked) 22.dp else 2.dp,
    animationSpec = tween(durationMillis = 180),
    label = "ios-switch-thumb"
  )

  val interactionSource = remember { MutableInteractionSource() }
  val clickableModifier = if (onCheckedChange != null) {
    Modifier.clickable(
      interactionSource = interactionSource,
      indication = null,
      enabled = enabled,
      role = Role.Switch,
      onClick = { onCheckedChange(!checked) }
    )
  } else {
    Modifier
  }

  Box(
    modifier = modifier
      .size(width = 51.dp, height = 31.dp)
      .alpha(if (enabled) 1f else 0.45f)
      .clip(CircleShape)
      .background(trackColor)
      .then(clickableModifier),
    contentAlignment = Alignment.CenterStart
  ) {
    Box(
      modifier = Modifier
        .offset(x = thumbOffset)
        .size(27.dp)
        .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
        .clip(CircleShape)
        .background(Color.White)
    )
  }
}

/**
 * Crisp 0.5dp iOS hairline divider.
 */
@Composable
fun IosHairlineDivider(
  modifier: Modifier = Modifier,
  startIndent: Dp = 0.dp
) {
  HorizontalDivider(
    modifier = modifier.padding(start = startIndent),
    thickness = 0.5.dp,
    color = IosColors.hairlineDivider()
  )
}

/**
 * Subtle right-side disclosure chevron ('>') for iOS-style rows.
 */
@Composable
fun IosChevron(
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
) {
  Icon(
    imageVector = SignalIcons.ChevronRight.imageVector,
    contentDescription = null,
    tint = tint,
    modifier = modifier.size(18.dp)
  )
}

/**
 * iOS Settings-style rounded inset grouped card container (14dp radius).
 */
@Composable
fun IosGroupedSection(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    shape = RoundedCornerShape(14.dp),
    color = IosColors.groupedCardContainer()
  ) {
    Column(content = content)
  }
}

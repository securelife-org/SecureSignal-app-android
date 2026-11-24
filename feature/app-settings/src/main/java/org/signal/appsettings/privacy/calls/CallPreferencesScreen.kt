/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.privacy.calls

import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewWrapper
import org.signal.appsettings.AppSettingsLazyColumn
import org.signal.appsettings.R
import org.signal.appsettings.privacy.calls.CallPreferencesState.ProximityMode
import org.signal.core.ui.compose.DayNightPreviews
import org.signal.core.ui.compose.Dialogs
import org.signal.core.ui.compose.Dividers
import org.signal.core.ui.compose.Rows
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons
import org.signal.core.ui.compose.SignalPreviewWrapper
import org.signal.core.ui.compose.Texts
import org.signal.core.ui.R as CoreUiR

@VisibleForTesting
object CallPreferencesTestTags {
  const val SCROLLER = "call-preferences-scroller"
  const val ROW_PIP_CORNER = "call-preferences-row-pip-corner"
  const val ROW_PIP_REMEMBER = "call-preferences-row-pip-remember"
  const val ROW_MIRROR_FRONT_CAMERA = "call-preferences-row-mirror-front-camera"
  const val ROW_KEEP_CAMERA_ON_SCREEN_OFF = "call-preferences-row-keep-camera-on-screen-off"
  const val ROW_SCREEN_SHARE_FRAMING = "call-preferences-row-screen-share-framing"
  const val ROW_NETWORK_HUD = "call-preferences-row-network-hud"
  const val ROW_PROXIMITY_MODE = "call-preferences-row-proximity-mode"
}

/**
 * Lets the user customize in-call PiP corner behavior, front camera mirroring, screen-share framing,
 * network stats overlay HUD, and proximity sensor behavior.
 */
@Composable
fun CallPreferencesScreen(
  state: CallPreferencesState,
  onEvent: (CallPreferencesEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  val pipCornerLabels = arrayOf(
    stringResource(R.string.CallPreferencesScreen__pip_corner_top_left),
    stringResource(R.string.CallPreferencesScreen__pip_corner_top_right),
    stringResource(R.string.CallPreferencesScreen__pip_corner_bottom_left),
    stringResource(R.string.CallPreferencesScreen__pip_corner_bottom_right)
  )
  val pipCornerValues = arrayOf("top_left", "top_right", "bottom_left", "bottom_right")

  val framingLabels = arrayOf(
    stringResource(R.string.CallPreferencesScreen__screen_share_fit),
    stringResource(R.string.CallPreferencesScreen__screen_share_fill)
  )
  val framingValues = arrayOf("fit", "fill")

  Scaffolds.Settings(
    title = stringResource(R.string.CallPreferencesScreen__title),
    onNavigationClick = { onEvent(CallPreferencesEvent.NavigateBackClicked) },
    navigationIcon = SignalIcons.ChevronLeftIos.imageVector,
    navigationContentDescription = stringResource(CoreUiR.string.CloseButton__content_description),
    modifier = modifier,
    expandableTitle = true
  ) { paddingValues ->
    AppSettingsLazyColumn(
      scaffoldPadding = paddingValues,
      modifier = Modifier.testTag(CallPreferencesTestTags.SCROLLER)
    ) {
      item {
        Texts.SectionHeader(text = stringResource(R.string.CallPreferencesScreen__pip_section))
      }

      item {
        Rows.RadioListRow(
          text = stringResource(R.string.CallPreferencesScreen__pip_default_corner),
          labels = pipCornerLabels,
          values = pipCornerValues,
          selectedValue = state.pipCorner,
          onSelected = { onEvent(CallPreferencesEvent.PipCornerSelected(it)) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_PIP_CORNER)
        )
      }

      item {
        Rows.ToggleRow(
          checked = state.rememberPipPosition,
          text = stringResource(R.string.CallPreferencesScreen__pip_remember_position),
          label = stringResource(R.string.CallPreferencesScreen__pip_remember_position_summary),
          onCheckChanged = { onEvent(CallPreferencesEvent.RememberPipPositionToggled(it)) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_PIP_REMEMBER)
        )
      }

      item {
        Dividers.Default()
      }

      item {
        Texts.SectionHeader(text = stringResource(R.string.CallPreferencesScreen__video_section))
      }

      item {
        Rows.ToggleRow(
          checked = state.mirrorFrontCamera,
          text = stringResource(R.string.CallPreferencesScreen__mirror_front_camera),
          label = stringResource(R.string.CallPreferencesScreen__mirror_front_camera_summary),
          onCheckChanged = { onEvent(CallPreferencesEvent.MirrorFrontCameraToggled(it)) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_MIRROR_FRONT_CAMERA)
        )
      }

      item {
        Rows.ToggleRow(
          checked = state.keepCameraOnScreenOff,
          text = stringResource(R.string.CallPreferencesScreen__keep_camera_on_screen_off),
          label = stringResource(R.string.CallPreferencesScreen__keep_camera_on_screen_off_summary),
          onCheckChanged = { onEvent(CallPreferencesEvent.KeepCameraOnScreenOffToggled(it)) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_KEEP_CAMERA_ON_SCREEN_OFF)
        )
      }

      item {
        Rows.RadioListRow(
          text = stringResource(R.string.CallPreferencesScreen__screen_share_framing),
          labels = framingLabels,
          values = framingValues,
          selectedValue = state.screenShareFraming,
          onSelected = { onEvent(CallPreferencesEvent.ScreenShareFramingSelected(it)) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_SCREEN_SHARE_FRAMING)
        )
      }

      item {
        Dividers.Default()
      }

      item {
        Texts.SectionHeader(text = stringResource(R.string.CallPreferencesScreen__hud_and_sensor_section))
      }

      item {
        Rows.ToggleRow(
          checked = state.networkHudEnabled,
          text = stringResource(R.string.CallPreferencesScreen__network_hud),
          label = stringResource(R.string.CallPreferencesScreen__network_hud_summary),
          onCheckChanged = { onEvent(CallPreferencesEvent.NetworkHudToggled(it)) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_NETWORK_HUD)
        )
      }

      item {
        Rows.TextRow(
          text = stringResource(R.string.CallPreferencesScreen__proximity_mode),
          label = stringResource(state.proximityMode.titleRes),
          onClick = { onEvent(CallPreferencesEvent.ProximityModeClicked) },
          modifier = Modifier.testTag(CallPreferencesTestTags.ROW_PROXIMITY_MODE)
        )
      }
    }

    when (state.dialog) {
      CallPreferencesState.Dialog.None -> Unit
      CallPreferencesState.Dialog.ProximityModePicker -> {
        ProximityModeDialog(
          selectedMode = state.proximityMode,
          onSelected = { onEvent(CallPreferencesEvent.ProximityModeSelected(it)) },
          onDismiss = { onEvent(CallPreferencesEvent.DialogDismissed) }
        )
      }
    }
  }
}

@Composable
private fun ProximityModeDialog(
  selectedMode: ProximityMode,
  onSelected: (ProximityMode) -> Unit,
  onDismiss: () -> Unit
) {
  Dialogs.BaseAlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier,
    title = {
      Text(text = stringResource(R.string.CallPreferencesScreen__proximity_mode))
    },
    text = {
      Column(Modifier.selectableGroup()) {
        ProximityMode.entries.forEach { mode ->
          val selected = mode == selectedMode
          Rows.RadioRow(
            selected = selected,
            text = stringResource(mode.titleRes),
            label = stringResource(mode.summaryRes),
            modifier = Modifier.selectable(
              selected = selected,
              onClick = { onSelected(mode) },
              role = Role.RadioButton
            )
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(android.R.string.cancel))
      }
    }
  )
}

private val ProximityMode.titleRes: Int
  @StringRes get() = when (this) {
    ProximityMode.STANDARD -> R.string.CallPreferencesScreen__proximity_standard
    ProximityMode.DELAYED -> R.string.CallPreferencesScreen__proximity_delayed
    ProximityMode.DISABLED -> R.string.CallPreferencesScreen__proximity_disabled
  }

private val ProximityMode.summaryRes: Int
  @StringRes get() = when (this) {
    ProximityMode.STANDARD -> R.string.CallPreferencesScreen__proximity_standard_summary
    ProximityMode.DELAYED -> R.string.CallPreferencesScreen__proximity_delayed_summary
    ProximityMode.DISABLED -> R.string.CallPreferencesScreen__proximity_disabled_summary
  }

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun CallPreferencesScreenPreview() {
  CallPreferencesScreen(
    state = CallPreferencesState(networkHudEnabled = true),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun CallPreferencesProximityDialogPreview() {
  CallPreferencesScreen(
    state = CallPreferencesState(
      proximityMode = ProximityMode.DELAYED,
      dialog = CallPreferencesState.Dialog.ProximityModePicker
    ),
    onEvent = {}
  )
}

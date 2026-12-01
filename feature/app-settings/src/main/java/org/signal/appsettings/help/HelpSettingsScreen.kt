/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.help

import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.tooling.preview.PreviewWrapper
import org.signal.appsettings.AppSettingsLazyColumn
import org.signal.appsettings.R
import org.signal.core.ui.compose.DayNightPreviews
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import org.signal.core.ui.compose.Dividers
import org.signal.core.ui.compose.IosGroupedSection
import org.signal.core.ui.compose.IosHairlineDivider
import org.signal.core.ui.compose.Rows
import org.signal.core.ui.compose.Rows.TextAndLabel
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons
import org.signal.core.ui.compose.SignalPreviewWrapper
import org.signal.core.ui.compose.Snackbars
import org.signal.core.ui.R as CoreUiR

@VisibleForTesting
object HelpSettingsTestTags {
  const val SCROLLER = "scroller"
  const val ROW_SUPPORT_CENTER = "row-support-center"
  const val ROW_CONTACT_US = "row-contact-us"
  const val ROW_VERSION = "row-version"
  const val ROW_DEBUG_LOG = "row-debug-log"
  const val ROW_LICENSES = "row-licenses"
  const val ROW_TERMS_AND_PRIVACY_POLICY = "row-terms-and-privacy-policy"
}

/**
 * Links to support, the app version, debug logs, and legal information.
 */
@Composable
fun HelpSettingsScreen(
  state: HelpSettingsState,
  onEvent: (HelpSettingsEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  Scaffolds.Settings(
    title = stringResource(R.string.preferences__help),
    onNavigationClick = { onEvent(HelpSettingsEvent.NavigateBackClicked) },
    navigationIcon = SignalIcons.ChevronLeftIos.imageVector,
    navigationContentDescription = stringResource(CoreUiR.string.CloseButton__content_description),
    snackbarHost = {
      Snackbars.Host(
        message = state.snackbar.message(),
        onDismissed = { onEvent(HelpSettingsEvent.SnackbarDismissed) }
      )
    },
    modifier = modifier,
    expandableTitle = true
  ) { contentPadding ->
    AppSettingsLazyColumn(
      scaffoldPadding = contentPadding,
      modifier = Modifier.testTag(HelpSettingsTestTags.SCROLLER)
    ) {
      item {
        Spacer(modifier = Modifier.height(8.dp))
        IosGroupedSection {
          Rows.TextRow(
            text = stringResource(R.string.HelpSettingsFragment__version),
            label = state.versionName,
            onLongClick = { onEvent(HelpSettingsEvent.VersionLongClicked) },
            modifier = Modifier.testTag(HelpSettingsTestTags.ROW_VERSION)
          )
          IosHairlineDivider(startIndent = 16.dp)
          Rows.TextRow(
            text = stringResource(R.string.HelpSettingsFragment__check_for_updates),
            label = state.versionName.takeIf { it.isNotBlank() }?.let { "v$it" },
            onClick = { onEvent(HelpSettingsEvent.CheckForUpdatesClicked) },
            showChevron = true
          )
          IosHairlineDivider(startIndent = 16.dp)
          Rows.TextRow(
            text = "What's new in SecureSignal",
            label = "All custom features added beyond Signal",
            onClick = { onEvent(HelpSettingsEvent.WhatsNewClicked) },
            showChevron = true
          )
          IosHairlineDivider(startIndent = 16.dp)
          Rows.TextRow(
            text = stringResource(R.string.HelpSettingsFragment__debug_log),
            label = "Full Signal debug log viewer & submit",
            onClick = { onEvent(HelpSettingsEvent.DebugLogClicked) },
            showChevron = true,
            modifier = Modifier.testTag(HelpSettingsTestTags.ROW_DEBUG_LOG)
          )
          IosHairlineDivider(startIndent = 16.dp)
          Rows.TextRow(
            text = "Generate debug report",
            label = "Quick local diagnostic summary (Copy / Share)",
            onClick = { onEvent(HelpSettingsEvent.GenerateDebugReportClicked) },
            showChevron = true
          )
          IosHairlineDivider(startIndent = 16.dp)
          Rows.TextRow(
            text = stringResource(R.string.HelpSettingsFragment__licenses),
            onClick = { onEvent(HelpSettingsEvent.LicensesClicked) },
            showChevron = true,
            modifier = Modifier.testTag(HelpSettingsTestTags.ROW_LICENSES)
          )
        }
      }

      item {
        LegalNotice()
      }
    }
  }
}

@Composable
private fun HelpSettingsState.Snackbar.message(): String? {
  return when (this) {
    HelpSettingsState.Snackbar.None -> null
    HelpSettingsState.Snackbar.VersionCopied -> stringResource(R.string.HelpSettingsFragment__copied_to_clipboard)
  }
}

@Composable
private fun LegalNotice() {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(Rows.defaultPadding()),
    verticalAlignment = Alignment.CenterVertically
  ) {
    TextAndLabel(
      label = listOf(
        stringResource(R.string.HelpFragment__copyright_signal_messenger),
        stringResource(R.string.HelpFragment__licenced_under_the_agplv3)
      ).joinToString("\n")
    )
  }
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun HelpSettingsScreenPreview() {
  HelpSettingsScreen(
    state = HelpSettingsState(versionName = "8.33.0"),
    onEvent = {}
  )
}

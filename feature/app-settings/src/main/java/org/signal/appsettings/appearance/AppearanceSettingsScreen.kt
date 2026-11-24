/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.appearance

import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import org.signal.core.ui.compose.theme.AppColorTheme
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.integerArrayResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.signal.appsettings.AppSettingsLazyColumn
import org.signal.appsettings.R
import org.signal.core.ui.compose.Buttons
import org.signal.core.ui.compose.DayNightPreviews
import org.signal.core.ui.compose.Dialogs
import org.signal.core.ui.compose.Dividers
import org.signal.core.ui.compose.Rows
import org.signal.core.ui.compose.Scaffolds
import org.signal.core.ui.compose.SignalIcons
import org.signal.core.ui.compose.SignalPreviewWrapper
import org.signal.core.ui.compose.Texts
import org.signal.core.ui.compose.horizontalGutters
import org.signal.core.ui.compose.theme.SignalTheme

@VisibleForTesting
object AppearanceSettingsTestTags {
  const val SCROLLER = "scroller"
  const val ROW_LANGUAGE = "row-language"
  const val ROW_THEME = "row-theme"
  const val ROW_OLED_BLACK = "row-oled-black"
  const val ROW_SENDER_NAME_FORMAT = "row-sender-name-format"
  const val ROW_CHAT_COLOR_AND_WALLPAPER = "row-chat-color-and-wallpaper"
  const val ROW_APP_ICON = "row-app-icon"
  const val ROW_MESSAGE_FONT_SIZE = "row-message-font-size"
  const val ROW_NAVIGATION_BAR_SIZE = "row-navigation-bar-size"
  const val BUTTON_NAVIGATION_BAR_NORMAL = "button-navigation-bar-normal"
  const val BUTTON_NAVIGATION_BAR_COMPACT = "button-navigation-bar-compact"
  const val BUTTON_NAVIGATION_BAR_CONFIRM = "button-navigation-bar-confirm"
}

/**
 * Allows the user to change language, theme, etc. from application settings.
 */
@Composable
fun AppearanceSettingsScreen(
  state: AppearanceSettingsState,
  onEvent: (AppearanceSettingsEvent) -> Unit,
  modifier: Modifier = Modifier
) {
  Scaffolds.Settings(
    title = stringResource(R.string.preferences__appearance),
    onNavigationClick = { onEvent(AppearanceSettingsEvent.NavigateBackClicked) },
    navigationIcon = SignalIcons.ArrowStart.imageVector,
    modifier = modifier,
    expandableTitle = true
  ) { paddingValues ->
    AppSettingsLazyColumn(
      scaffoldPadding = paddingValues,
      modifier = Modifier.testTag(AppearanceSettingsTestTags.SCROLLER)
    ) {
      item {
        Rows.RadioListRow(
          text = stringResource(R.string.preferences__language),
          labels = stringArrayResource(R.array.language_entries),
          values = stringArrayResource(R.array.language_values),
          selectedValue = state.language,
          onSelected = { onEvent(AppearanceSettingsEvent.LanguageSelected(it)) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_LANGUAGE)
        )
      }

      item {
        val themes = state.availableThemes

        Rows.RadioListRow(
          text = stringResource(R.string.preferences__theme),
          labels = themes.map { stringResource(it.labelRes) }.toTypedArray(),
          values = themes.map { it.name }.toTypedArray(),
          selectedValue = state.theme.name,
          onSelected = { onEvent(AppearanceSettingsEvent.ThemeSelected(AppearanceSettingsState.Theme.valueOf(it))) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_THEME)
        )
      }

      item {
        Rows.TextRow(
          text = stringResource(R.string.preferences__chat_color_and_wallpaper),
          onClick = { onEvent(AppearanceSettingsEvent.ChatColorAndWallpaperClicked) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_CHAT_COLOR_AND_WALLPAPER)
        )
      }

      if (state.isAppIconSupported) {
        item {
          Rows.TextRow(
            text = stringResource(R.string.preferences__app_icon),
            onClick = { onEvent(AppearanceSettingsEvent.AppIconClicked) },
            modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_APP_ICON)
          )
        }
      }

      item {
        Dividers.Default()
      }

      item {
        Texts.SectionHeader(text = stringResource(R.string.preferences__color_theme_section))
      }

      item {
        val isPreviewDark = when (state.theme) {
          AppearanceSettingsState.Theme.DARK -> true
          AppearanceSettingsState.Theme.LIGHT -> false
          AppearanceSettingsState.Theme.SYSTEM -> isSystemInDarkTheme()
        }
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(state.availableAppColorThemes, key = { it.id }) { colorTheme ->
            ThemeSwatchCard(
              colorTheme = colorTheme,
              selected = state.appColorTheme == colorTheme,
              isDarkPreview = isPreviewDark,
              isOledBlack = state.isOledBlackModeEnabled,
              customHex = state.customAccentHex,
              onClick = { onEvent(AppearanceSettingsEvent.AppColorThemeSelected(colorTheme)) }
            )
          }
        }
      }

      item {
        Texts.SectionHeader(text = stringResource(R.string.preferences__visual_and_oled_section))
      }

      item {
        Rows.ToggleRow(
          checked = state.isOledBlackModeEnabled,
          text = stringResource(R.string.preferences__oled_black_mode),
          label = stringResource(R.string.preferences__oled_black_mode_summary),
          onCheckChanged = { onEvent(AppearanceSettingsEvent.OledBlackModeToggled(it)) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_OLED_BLACK)
        )
      }

      item {
        Dividers.Default()
      }

      item {
        Texts.SectionHeader(text = stringResource(R.string.preferences__chat_display_section))
      }

      item {
        Rows.RadioListRow(
          text = stringResource(R.string.AppearanceSettings__bubble_corner_style),
          labels = arrayOf(
            stringResource(R.string.bubble_corner_sharp),
            stringResource(R.string.bubble_corner_rounded),
            stringResource(R.string.bubble_corner_pill)
          ),
          values = arrayOf("sharp", "rounded", "pill"),
          selectedValue = state.bubbleCornerStyle,
          onSelected = { onEvent(AppearanceSettingsEvent.BubbleCornerStyleSelected(it)) }
        )
      }

      item {
        Rows.ToggleRow(
          checked = state.isCompactChatListEnabled,
          text = stringResource(R.string.AppearanceSettings__compact_chat_list),
          label = stringResource(R.string.AppearanceSettings__compact_chat_list_summary),
          onCheckChanged = { onEvent(AppearanceSettingsEvent.CompactChatListToggled(it)) }
        )
      }

      item {
        val formats = AppearanceSettingsState.SenderNameFormat.entries

        Rows.RadioListRow(
          text = stringResource(R.string.preferences__sender_name_format),
          labels = formats.map { stringResource(it.labelRes) }.toTypedArray(),
          values = formats.map { it.value }.toTypedArray(),
          selectedValue = state.senderNameFormat.value,
          onSelected = { onEvent(AppearanceSettingsEvent.SenderNameFormatSelected(AppearanceSettingsState.SenderNameFormat.fromValue(it))) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_SENDER_NAME_FORMAT)
        )
      }

      item {
        Rows.RadioListRow(
          text = stringResource(R.string.preferences_chats__message_text_size),
          labels = stringArrayResource(R.array.pref_message_font_size_entries),
          values = integerArrayResource(R.array.pref_message_font_size_values).map { it.toString() }.toTypedArray(),
          selectedValue = state.messageFontSize.toString(),
          onSelected = { onEvent(AppearanceSettingsEvent.MessageFontSizeSelected(it.toInt())) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_MESSAGE_FONT_SIZE)
        )
      }

      item {
        val label = if (state.isCompactNavigationBar) {
          R.string.preferences_compact
        } else {
          R.string.preferences_normal
        }

        Rows.TextRow(
          text = stringResource(R.string.preferences_navigation_bar_size),
          label = stringResource(label),
          onClick = { onEvent(AppearanceSettingsEvent.NavigationBarSizeClicked) },
          modifier = Modifier.testTag(AppearanceSettingsTestTags.ROW_NAVIGATION_BAR_SIZE)
        )
      }
    }

    when (val dialog = state.dialog) {
      AppearanceSettingsState.Dialog.CustomAccentHex -> {
        var hexInput by remember(state.customAccentHex) { mutableStateOf(state.customAccentHex) }
        val previewColor = AppColorTheme.parseHexColorOrNull(hexInput)
        AlertDialog(
          onDismissRequest = { onEvent(AppearanceSettingsEvent.DialogDismissed) },
          title = { Text(text = stringResource(R.string.AppearanceSettings__custom_hex_title)) },
          text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(previewColor ?: MaterialTheme.colorScheme.outlineVariant)
              )
              OutlinedTextField(
                value = hexInput,
                onValueChange = { if (it.length <= 9) hexInput = it },
                singleLine = true,
                label = { Text(text = stringResource(R.string.AppearanceSettings__custom_hex_hint)) }
              )
            }
          },
          confirmButton = {
            TextButton(
              enabled = previewColor != null,
              onClick = { onEvent(AppearanceSettingsEvent.CustomAccentHexSaved(hexInput)) }
            ) {
              Text(text = stringResource(android.R.string.ok))
            }
          },
          dismissButton = {
            TextButton(onClick = { onEvent(AppearanceSettingsEvent.DialogDismissed) }) {
              Text(text = stringResource(android.R.string.cancel))
            }
          }
        )
      }
      AppearanceSettingsState.Dialog.None -> Unit
      is AppearanceSettingsState.Dialog.ConfirmLanguageChange -> {
        Dialogs.SimpleAlertDialog(
          title = "",
          body = stringResource(R.string.preferences_language_change_confirmation_message),
          confirm = stringResource(android.R.string.ok),
          dismiss = stringResource(android.R.string.cancel),
          onConfirm = { onEvent(AppearanceSettingsEvent.LanguageChangeConfirmed) },
          onDeny = { onEvent(AppearanceSettingsEvent.DialogDismissed) },
          onDismissRequest = { onEvent(AppearanceSettingsEvent.DialogDismissed) }
        )
      }
      is AppearanceSettingsState.Dialog.NavigationBarSize -> NavigationBarSizeDialog(dialog = dialog, onEvent = onEvent)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NavigationBarSizeDialog(
  dialog: AppearanceSettingsState.Dialog.NavigationBarSize,
  onEvent: (AppearanceSettingsEvent) -> Unit
) {
  Dialog(onDismissRequest = { onEvent(AppearanceSettingsEvent.DialogDismissed) }) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = SignalTheme.colors.colorSurface2
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.verticalScroll(rememberScrollState())
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .horizontalGutters()
            .padding(bottom = 16.dp)
        ) {
          Image(
            painter = painterResource(if (dialog.isCompact) R.drawable.navbar_compact else R.drawable.navbar_normal),
            contentDescription = null
          )
        }

        Text(
          text = stringResource(R.string.ChooseNavigationBarStyleFragment__navigation_bar_size),
          style = MaterialTheme.typography.headlineSmall,
          modifier = Modifier
            .horizontalGutters()
            .padding(top = 24.dp)
        )

        SingleChoiceSegmentedButtonRow(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalGutters()
            .padding(top = 16.dp)
        ) {
          SegmentedButton(
            selected = !dialog.isCompact,
            onClick = { onEvent(AppearanceSettingsEvent.NavigationBarSizeSelected(isCompact = false)) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag(AppearanceSettingsTestTags.BUTTON_NAVIGATION_BAR_NORMAL)
          ) {
            Text(stringResource(R.string.ChooseNavigationBarStyleFragment__normal))
          }

          SegmentedButton(
            selected = dialog.isCompact,
            onClick = { onEvent(AppearanceSettingsEvent.NavigationBarSizeSelected(isCompact = true)) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag(AppearanceSettingsTestTags.BUTTON_NAVIGATION_BAR_COMPACT)
          ) {
            Text(stringResource(R.string.ChooseNavigationBarStyleFragment__compact))
          }
        }

        Buttons.LargeTonal(
          onClick = { onEvent(AppearanceSettingsEvent.NavigationBarSizeConfirmed) },
          modifier = Modifier
            .padding(vertical = 28.dp)
            .testTag(AppearanceSettingsTestTags.BUTTON_NAVIGATION_BAR_CONFIRM)
        ) {
          Text(stringResource(android.R.string.ok))
        }
      }
    }
  }
}

private val AppearanceSettingsState.Theme.labelRes: Int
  @StringRes get() = when (this) {
    AppearanceSettingsState.Theme.SYSTEM -> R.string.preferences__system_default
    AppearanceSettingsState.Theme.LIGHT -> R.string.preferences__light_theme
    AppearanceSettingsState.Theme.DARK -> R.string.preferences__dark_theme
  }

private val AppearanceSettingsState.SenderNameFormat.labelRes: Int
  @StringRes get() = when (this) {
    AppearanceSettingsState.SenderNameFormat.DEFAULT -> R.string.sender_name_format_default
    AppearanceSettingsState.SenderNameFormat.GIVEN_FIRST -> R.string.sender_name_format_given_first
    AppearanceSettingsState.SenderNameFormat.USERNAME_ONLY -> R.string.sender_name_format_username_only
    AppearanceSettingsState.SenderNameFormat.SHORT_FIRST_LAST_INITIAL -> R.string.sender_name_format_short_first_last_initial
    AppearanceSettingsState.SenderNameFormat.CONTACT_FIRST -> R.string.sender_name_format_contact_first
  }

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun AppearanceSettingsScreenPreview() {
  AppearanceSettingsScreen(
    state = AppearanceSettingsState(language = "en"),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun AppearanceSettingsScreenConfirmLanguagePreview() {
  AppearanceSettingsScreen(
    state = AppearanceSettingsState(dialog = AppearanceSettingsState.Dialog.ConfirmLanguageChange("de")),
    onEvent = {}
  )
}

@PreviewWrapper(SignalPreviewWrapper::class)
@DayNightPreviews
@Composable
private fun AppearanceSettingsScreenNavigationBarSizePreview() {
  AppearanceSettingsScreen(
    state = AppearanceSettingsState(dialog = AppearanceSettingsState.Dialog.NavigationBarSize(isCompact = true)),
    onEvent = {}
  )
}

@Composable
private fun ThemeSwatchCard(
  colorTheme: AppColorTheme,
  selected: Boolean,
  isDarkPreview: Boolean,
  isOledBlack: Boolean,
  customHex: String = "#00E676",
  onClick: () -> Unit
) {
  val surfaceBg = when {
    isDarkPreview && isOledBlack -> Color.Black
    isDarkPreview -> colorTheme.darkSurface
    else -> colorTheme.lightSurface
  }
  val incomingBubble = if (isDarkPreview) colorTheme.darkSurfaceVariant else colorTheme.lightSurfaceVariant
  val accentColor = colorTheme.resolvedPrimary(isDarkPreview, customHex)
  val borderColor = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(96.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(4.dp)
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = surfaceBg,
      border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
      modifier = Modifier
        .width(88.dp)
        .height(72.dp)
    ) {
      Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.padding(8.dp)
      ) {
        Box(
          modifier = Modifier
            .width(44.dp)
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(incomingBubble)
        )
        Box(
          modifier = Modifier
            .align(Alignment.End)
            .width(48.dp)
            .height(14.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(accentColor)
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(accentColor)
          )
          if (selected) {
            Text(
              text = "✓",
              color = accentColor,
              style = MaterialTheme.typography.labelSmall
            )
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(colorTheme.labelRes),
      style = MaterialTheme.typography.labelSmall,
      color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center
    )
  }
}

private val AppColorTheme.labelRes: Int
  @StringRes get() = when (this) {
    AppColorTheme.STEALTH_EMERALD -> R.string.app_theme_stealth_emerald
    AppColorTheme.MIDNIGHT_CYAN -> R.string.app_theme_midnight_cyan
    AppColorTheme.TACTICAL_AMBER -> R.string.app_theme_tactical_amber
    AppColorTheme.CRIMSON_OPS -> R.string.app_theme_crimson_ops
    AppColorTheme.MONOCHROME_GHOST -> R.string.app_theme_monochrome_ghost
    AppColorTheme.NORD_FROST -> R.string.app_theme_nord_frost
    AppColorTheme.DRACULA -> R.string.app_theme_dracula
    AppColorTheme.CATPPUCCIN_MOCHA -> R.string.app_theme_catppuccin_mocha
    AppColorTheme.MATERIAL_YOU -> R.string.app_theme_material_you
    AppColorTheme.CUSTOM -> R.string.app_theme_custom
  }

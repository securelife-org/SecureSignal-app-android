/*
 * Copyright 2023 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.appicon

import android.content.ComponentName
import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import org.signal.appsettings.R

/**
 * @param labelResId The launcher label shown with this icon, or null to use the app's own name.
 */
enum class AppIconPreset(private val componentName: String, @DrawableRes val iconPreviewResId: Int, @StringRes val labelResId: Int?) {
  DEFAULT(".RoutingActivity", R.drawable.ic_app_icon_default_top_preview, null),
  WHITE(".RoutingActivityAltWhite", R.drawable.ic_app_icon_signal_white_top_preview, null),
  COLOR(".RoutingActivityAltColor", R.drawable.ic_app_icon_signal_color_top_preview, null),
  DARK(".RoutingActivityAltDark", R.drawable.ic_app_icon_signal_dark_top_preview, null),
  DARK_VARIANT(".RoutingActivityAltDarkVariant", R.drawable.ic_app_icon_signal_dark_variant_top_preview, null),
  CALCULATOR(".RoutingActivityAltCalculator", R.drawable.ic_app_icon_calculator_top_preview, R.string.app_icon_label_calculator),
  CLOCK(".RoutingActivityAltClock", R.drawable.ic_app_icon_clock_top_preview, R.string.app_icon_label_clock),
  CALENDAR(".RoutingActivityAltCalendar", R.drawable.ic_app_icon_calendar_top_preview, R.string.app_icon_label_calendar);

  fun getComponentName(context: Context): ComponentName {
    val applicationContext = context.applicationContext
    return ComponentName(applicationContext, "org.thoughtcrime.securesms" + componentName)
  }
}

/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.appsettings.privacy.calls

/**
 * One-shot side effects carried out by the host of [CallPreferencesScreen].
 *
 * Actions are logged, so be sure `toString()` contains nothing sensitive.
 */
sealed interface CallPreferencesAction {
  data object NavigateBack : CallPreferencesAction
}

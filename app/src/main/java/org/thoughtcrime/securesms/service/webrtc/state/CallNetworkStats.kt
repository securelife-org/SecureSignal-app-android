/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.service.webrtc.state

import androidx.compose.runtime.Immutable
import org.webrtc.PeerConnection

@Immutable
data class CallNetworkStats(
  val adapterType: PeerConnection.AdapterType = PeerConnection.AdapterType.UNKNOWN,
  val isAlwaysRelay: Boolean = false,
  val isLowBandwidth: Boolean = false,
  val lastUpdatedMs: Long = 0L
)

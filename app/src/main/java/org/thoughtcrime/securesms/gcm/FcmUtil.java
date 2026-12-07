package org.thoughtcrime.securesms.gcm;

import android.content.Context;

import androidx.annotation.WorkerThread;

import org.signal.core.util.logging.Log;

import java.util.Optional;

public final class FcmUtil {

  private static final String TAG = Log.tag(FcmUtil.class);

  /**
   * SecureSignal uses a distinct applicationId without Signal's private Firebase server key,
   * so FCM push cannot wake the app. Always return empty to enforce persistent WebSocket delivery.
   */
  @WorkerThread
  public static Optional<String> getToken(Context context) {
    Log.d(TAG, "FCM disabled in SecureSignal; using persistent WebSocket delivery.");
    return Optional.empty();
  }
}

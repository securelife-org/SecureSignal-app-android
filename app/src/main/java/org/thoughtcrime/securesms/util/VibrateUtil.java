package org.thoughtcrime.securesms.util;

import android.content.Context;

import androidx.annotation.NonNull;

public final class VibrateUtil {

  private VibrateUtil() { }

  public static void vibrateTick(@NonNull Context context) {
    // Vibration removed from the entire app
  }

  public static void vibrate(@NonNull Context context, int duration) {
    // Vibration removed from the entire app
  }

  public static boolean isHapticFeedbackEnabled(@NonNull Context context) {
    return false;
  }
}

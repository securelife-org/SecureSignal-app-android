package org.thoughtcrime.securesms.wallpaper;

import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.airbnb.lottie.SimpleColorFilter;

import org.signal.core.ui.util.ThemeUtil;
import org.thoughtcrime.securesms.keyvalue.SignalStore;

public final class ChatWallpaperDimLevelUtil {

  private ChatWallpaperDimLevelUtil() {
  }

  private static float resolveDimLevel(@NonNull Context context, @NonNull ChatWallpaper chatWallpaper) {
    float userDim = SignalStore.settings().getWallpaperDimLevel();
    if (ThemeUtil.isDarkTheme(context)) {
      return Math.max(0f, Math.min(1f, userDim));
    } else {
      return userDim > 0.20f ? Math.max(0f, Math.min(1f, userDim)) : 0f;
    }
  }

  public static void applyDimLevelForNightMode(@NonNull View dimmer, @NonNull ChatWallpaper chatWallpaper) {
    float dim = resolveDimLevel(dimmer.getContext(), chatWallpaper);
    if (dim > 0f) {
      dimmer.setAlpha(dim);
      dimmer.setVisibility(View.VISIBLE);
    } else {
      dimmer.setVisibility(View.GONE);
    }
  }

  public static @Nullable ColorFilter getDimColorFilterForNightMode(@NonNull Context context, @NonNull ChatWallpaper chatWallpaper) {
    float dim = resolveDimLevel(context, chatWallpaper);
    if (dim > 0f) {
      int color = Color.argb(Math.round(0xFF * dim), 0, 0, 0);
      return new SimpleColorFilter(color);
    } else {
      return null;
    }
  }
}

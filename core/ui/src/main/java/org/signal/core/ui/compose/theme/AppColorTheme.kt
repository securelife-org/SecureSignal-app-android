package org.signal.core.ui.compose.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.signal.core.ui.CoreUiDependencies

enum class AppColorTheme(
  val id: String,
  val darkPrimary: Color,
  val darkPrimaryContainer: Color,
  val darkOnPrimary: Color,
  val darkOnPrimaryContainer: Color,
  val darkSurface: Color,
  val darkSurfaceVariant: Color,
  val lightPrimary: Color,
  val lightPrimaryContainer: Color,
  val lightOnPrimary: Color,
  val lightOnPrimaryContainer: Color,
  val lightSurface: Color,
  val lightSurfaceVariant: Color,
  val bubbleAccentArgb: Int
) {
  STEALTH_EMERALD(
    id = "stealth_emerald",
    darkPrimary = Color(0xFF00E676),
    darkPrimaryContainer = Color(0xFF004D25),
    darkOnPrimary = Color(0xFF00210D),
    darkOnPrimaryContainer = Color(0xFFB9F6CA),
    darkSurface = Color(0xFF0E1210),
    darkSurfaceVariant = Color(0xFF1A221E),
    lightPrimary = Color(0xFF00A846),
    lightPrimaryContainer = Color(0xFFC8F7DC),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF003914),
    lightSurface = Color(0xFFF7FBF8),
    lightSurfaceVariant = Color(0xFFE3ECE6),
    bubbleAccentArgb = 0xFF00A846.toInt()
  ),
  MIDNIGHT_CYAN(
    id = "midnight_cyan",
    darkPrimary = Color(0xFF00E5FF),
    darkPrimaryContainer = Color(0xFF004D59),
    darkOnPrimary = Color(0xFF002026),
    darkOnPrimaryContainer = Color(0xFFB2F5FF),
    darkSurface = Color(0xFF0B1219),
    darkSurfaceVariant = Color(0xFF16222E),
    lightPrimary = Color(0xFF00838F),
    lightPrimaryContainer = Color(0xFFB2EBF2),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF002A30),
    lightSurface = Color(0xFFF5FAFC),
    lightSurfaceVariant = Color(0xFFE0ECEF),
    bubbleAccentArgb = 0xFF00838F.toInt()
  ),
  TACTICAL_AMBER(
    id = "tactical_amber",
    darkPrimary = Color(0xFFFFB300),
    darkPrimaryContainer = Color(0xFF4D3500),
    darkOnPrimary = Color(0xFF241700),
    darkOnPrimaryContainer = Color(0xFFFFE082),
    darkSurface = Color(0xFF14120D),
    darkSurfaceVariant = Color(0xFF262218),
    lightPrimary = Color(0xFFB26A00),
    lightPrimaryContainer = Color(0xFFFFE4B8),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF361D00),
    lightSurface = Color(0xFFFDFBF6),
    lightSurfaceVariant = Color(0xFFEEE8DA),
    bubbleAccentArgb = 0xFFB26A00.toInt()
  ),
  CRIMSON_OPS(
    id = "crimson_ops",
    darkPrimary = Color(0xFFFF5252),
    darkPrimaryContainer = Color(0xFF5C1014),
    darkOnPrimary = Color(0xFF2B0002),
    darkOnPrimaryContainer = Color(0xFFFFCDD2),
    darkSurface = Color(0xFF160D0E),
    darkSurfaceVariant = Color(0xFF281A1C),
    lightPrimary = Color(0xFFC62828),
    lightPrimaryContainer = Color(0xFFFFCDD2),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF410002),
    lightSurface = Color(0xFFFDF7F7),
    lightSurfaceVariant = Color(0xFFF0E1E2),
    bubbleAccentArgb = 0xFFC62828.toInt()
  ),
  MONOCHROME_GHOST(
    id = "monochrome_ghost",
    darkPrimary = Color(0xFFFFFFFF),
    darkPrimaryContainer = Color(0xFF333333),
    darkOnPrimary = Color(0xFF000000),
    darkOnPrimaryContainer = Color(0xFFF0F0F0),
    darkSurface = Color(0xFF101010),
    darkSurfaceVariant = Color(0xFF212121),
    lightPrimary = Color(0xFF1A1A1A),
    lightPrimaryContainer = Color(0xFFE0E0E0),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF000000),
    lightSurface = Color(0xFFFAFAFA),
    lightSurfaceVariant = Color(0xFFE8E8E8),
    bubbleAccentArgb = 0xFF2B2B2B.toInt()
  ),
  NORD_FROST(
    id = "nord_frost",
    darkPrimary = Color(0xFF88C0D0),
    darkPrimaryContainer = Color(0xFF3B4252),
    darkOnPrimary = Color(0xFF1A2229),
    darkOnPrimaryContainer = Color(0xFFD8DEE9),
    darkSurface = Color(0xFF2E3440),
    darkSurfaceVariant = Color(0xFF3B4252),
    lightPrimary = Color(0xFF5E81AC),
    lightPrimaryContainer = Color(0xFFD8DEE9),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF1E2B3C),
    lightSurface = Color(0xFFECEFF4),
    lightSurfaceVariant = Color(0xFFD8DEE9),
    bubbleAccentArgb = 0xFF5E81AC.toInt()
  ),
  DRACULA(
    id = "dracula",
    darkPrimary = Color(0xFFBD93F9),
    darkPrimaryContainer = Color(0xFF44475A),
    darkOnPrimary = Color(0xFF1E1033),
    darkOnPrimaryContainer = Color(0xFFF8F8F2),
    darkSurface = Color(0xFF282A36),
    darkSurfaceVariant = Color(0xFF383A4A),
    lightPrimary = Color(0xFF7C4DFF),
    lightPrimaryContainer = Color(0xFFE8DDFF),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF27006B),
    lightSurface = Color(0xFFF8F7FC),
    lightSurfaceVariant = Color(0xFFE8E4F2),
    bubbleAccentArgb = 0xFF7C4DFF.toInt()
  ),
  CATPPUCCIN_MOCHA(
    id = "catppuccin_mocha",
    darkPrimary = Color(0xFFCBA6F7),
    darkPrimaryContainer = Color(0xFF313244),
    darkOnPrimary = Color(0xFF1E1030),
    darkOnPrimaryContainer = Color(0xFFCDD6F4),
    darkSurface = Color(0xFF1E1E2E),
    darkSurfaceVariant = Color(0xFF313244),
    lightPrimary = Color(0xFF8839EF),
    lightPrimaryContainer = Color(0xFFECDDFE),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF2D0066),
    lightSurface = Color(0xFFEFF1F5),
    lightSurfaceVariant = Color(0xFFDCE0E8),
    bubbleAccentArgb = 0xFF8839EF.toInt()
  ),
  MATERIAL_YOU(
    id = "material_you",
    darkPrimary = Color(0xFF00E676),
    darkPrimaryContainer = Color(0xFF004D25),
    darkOnPrimary = Color(0xFF00210D),
    darkOnPrimaryContainer = Color(0xFFB9F6CA),
    darkSurface = Color(0xFF1B1C1F),
    darkSurfaceVariant = Color(0xFF2F3035),
    lightPrimary = Color(0xFF00A846),
    lightPrimaryContainer = Color(0xFFC8F7DC),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF003914),
    lightSurface = Color(0xFFFBFCFF),
    lightSurfaceVariant = Color(0xFFE7EBF3),
    bubbleAccentArgb = 0xFF00A846.toInt()
  ),
  CUSTOM(
    id = "custom",
    darkPrimary = Color(0xFF00E676),
    darkPrimaryContainer = Color(0xFF1F2421),
    darkOnPrimary = Color(0xFF000000),
    darkOnPrimaryContainer = Color(0xFFE8EAED),
    darkSurface = Color(0xFF121316),
    darkSurfaceVariant = Color(0xFF202227),
    lightPrimary = Color(0xFF00A846),
    lightPrimaryContainer = Color(0xFFE2E6EA),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightOnPrimaryContainer = Color(0xFF1B1B1D),
    lightSurface = Color(0xFFFBFCFF),
    lightSurfaceVariant = Color(0xFFE7EBF3),
    bubbleAccentArgb = 0xFF00A846.toInt()
  );

  fun resolvedPrimary(isDarkMode: Boolean, customHex: String = CoreUiDependencies.customAccentHex): Color {
    if (this == CUSTOM) {
      val parsed = parseHexColorOrNull(customHex)
      if (parsed != null) return parsed
    }
    return if (isDarkMode) darkPrimary else lightPrimary
  }

  fun resolvedBubbleArgb(customHex: String = CoreUiDependencies.customAccentHex): Int {
    if (this == CUSTOM) {
      val parsed = parseHexColorOrNull(customHex)
      if (parsed != null) {
        return android.graphics.Color.argb(
          255,
          (parsed.red * 255).toInt(),
          (parsed.green * 255).toInt(),
          (parsed.blue * 255).toInt()
        )
      }
    }
    return bubbleAccentArgb
  }

  fun toColorScheme(context: Context, isDarkMode: Boolean, oledBlackModeEnabled: Boolean): ColorScheme {
    if (this == CUSTOM) {
      val accent = resolvedPrimary(isDarkMode)
      return if (isDarkMode) {
        darkColorScheme(
          primary = accent,
          primaryContainer = accent.copy(alpha = 0.25f),
          secondary = accent.copy(alpha = 0.85f),
          secondaryContainer = darkSurfaceVariant,
          surface = if (oledBlackModeEnabled) Color.Black else darkSurface,
          surfaceVariant = if (oledBlackModeEnabled) Color(0xFF0A0A0D) else darkSurfaceVariant,
          background = if (oledBlackModeEnabled) Color.Black else darkSurface,
          onPrimary = Color.Black,
          onPrimaryContainer = Color(0xFFE8EAED),
          onSurface = Color(0xFFE8EAED),
          onSurfaceVariant = Color(0xFFC2C6CC),
          onBackground = Color(0xFFE8EAED),
          surfaceTint = accent
        )
      } else {
        lightColorScheme(
          primary = accent,
          primaryContainer = accent.copy(alpha = 0.18f),
          secondary = accent.copy(alpha = 0.85f),
          secondaryContainer = lightSurfaceVariant,
          surface = lightSurface,
          surfaceVariant = lightSurfaceVariant,
          background = lightSurface,
          onPrimary = Color.White,
          onPrimaryContainer = Color(0xFF1B1B1D),
          onSurface = Color(0xFF1B1B1D),
          onSurfaceVariant = Color(0xFF545863),
          onBackground = Color(0xFF1B1B1D),
          surfaceTint = accent
        )
      }
    }
    if (this == MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val dyn = if (isDarkMode) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      return if (isDarkMode && oledBlackModeEnabled) {
        dyn.copy(
          surface = Color.Black,
          background = Color.Black,
          surfaceVariant = Color(0xFF0A0A0D)
        )
      } else {
        dyn
      }
    }

    return if (isDarkMode) {
      darkColorScheme(
        primary = darkPrimary,
        primaryContainer = darkPrimaryContainer,
        secondary = darkPrimary.copy(alpha = 0.85f),
        secondaryContainer = darkSurfaceVariant,
        surface = if (oledBlackModeEnabled) Color.Black else darkSurface,
        surfaceVariant = if (oledBlackModeEnabled) Color(0xFF0A0A0D) else darkSurfaceVariant,
        surfaceContainerLowest = if (oledBlackModeEnabled) Color.Black else darkSurface,
        surfaceContainerLow = if (oledBlackModeEnabled) Color.Black else darkSurface,
        surfaceContainer = if (oledBlackModeEnabled) Color.Black else darkSurface,
        surfaceContainerHigh = if (oledBlackModeEnabled) Color(0xFF08080A) else darkSurfaceVariant,
        surfaceContainerHighest = if (oledBlackModeEnabled) Color(0xFF101014) else darkSurfaceVariant,
        background = if (oledBlackModeEnabled) Color.Black else darkSurface,
        error = Color(0xFFFFB4A9),
        errorContainer = Color(0xFF930006),
        onPrimary = darkOnPrimary,
        onPrimaryContainer = darkOnPrimaryContainer,
        onSecondary = darkOnPrimary,
        onSecondaryContainer = Color(0xFFE2E2E6),
        onSurface = Color(0xFFE8EAED),
        onSurfaceVariant = Color(0xFFC2C6CC),
        onBackground = Color(0xFFE8EAED),
        outline = Color(0xFF5C5E65),
        outlineVariant = Color(0xFF3A3C42),
        surfaceTint = darkPrimary
      )
    } else {
      lightColorScheme(
        primary = lightPrimary,
        primaryContainer = lightPrimaryContainer,
        secondary = lightPrimary.copy(alpha = 0.85f),
        secondaryContainer = lightSurfaceVariant,
        surface = lightSurface,
        surfaceVariant = lightSurfaceVariant,
        background = lightSurface,
        error = Color(0xFFBA1B1B),
        errorContainer = Color(0xFFFFDAD4),
        onPrimary = lightOnPrimary,
        onPrimaryContainer = lightOnPrimaryContainer,
        onSecondary = lightOnPrimary,
        onSecondaryContainer = Color(0xFF151D2C),
        onSurface = Color(0xFF1B1B1D),
        onSurfaceVariant = Color(0xFF545863),
        onBackground = Color(0xFF1B1B1D),
        outline = Color(0xFF83868D),
        outlineVariant = Color(0xFFD0D4DB),
        surfaceTint = lightPrimary
      )
    }
  }

  companion object {
    @JvmStatic
    fun parseHexColorOrNull(hex: String?): Color? {
      if (hex.isNullOrBlank()) return null
      val normalized = if (hex.startsWith("#")) hex.trim() else "#${hex.trim()}"
      return try {
        if (normalized.length == 7 || normalized.length == 9) {
          Color(android.graphics.Color.parseColor(normalized))
        } else {
          null
        }
      } catch (_: Throwable) {
        null
      }
    }

    @JvmStatic
    fun fromId(id: String?): AppColorTheme {
      return entries.firstOrNull { it.id == id } ?: STEALTH_EMERALD
    }
  }
}

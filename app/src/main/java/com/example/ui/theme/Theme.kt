package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PakpakSemanticColors(
  val verified: Color = StatusVerifiedGreen,
  val pending: Color = StatusPendingAmber,
  val rejected: Color = StatusRejectedRed,
  val accentGold: Color = PakpakGold,
)

private val LightSemanticColors =
  PakpakSemanticColors(
    verified = StatusVerifiedGreen,
    pending = StatusPendingAmber,
    rejected = StatusRejectedRed,
    accentGold = PakpakGold,
  )

private val DarkSemanticColors =
  PakpakSemanticColors(
    verified = StatusVerifiedGreenDark,
    pending = StatusPendingAmberDark,
    rejected = StatusRejectedRedDark,
    accentGold = PakpakGoldBright,
  )

val LocalPakpakSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val PakpakLightColorScheme =
  lightColorScheme(
    primary = PakpakCrimson,
    onPrimary = PakpakPaper,
    primaryContainer = PakpakCrimsonContainerLight,
    onPrimaryContainer = PakpakCrimson,
    secondary = PakpakGold,
    onSecondary = PakpakObsidian,
    secondaryContainer = PakpakGoldContainerLight,
    onSecondaryContainer = PakpakObsidian,
    tertiary = PakpakForestLight,
    onTertiary = PakpakPaper,
    tertiaryContainer = PakpakForestContainerLight,
    onTertiaryContainer = PakpakOnForestContainerLight,
    error = PakpakErrorLight,
    onError = PakpakPaper,
    errorContainer = PakpakErrorContainerLight,
    onErrorContainer = PakpakOnErrorContainerLight,
    background = PakpakIvory,
    onBackground = PakpakInkLight,
    surface = PakpakPaper,
    onSurface = PakpakInkLight,
    surfaceVariant = PakpakWarmStone,
    onSurfaceVariant = PakpakMutedLight,
    surfaceContainerLow = PakpakWarmCream,
    surfaceContainer = PakpakWarmCream,
    surfaceContainerHigh = PakpakWarmStone,
    outline = PakpakOutlineLight,
    outlineVariant = PakpakOutlineLight.copy(alpha = 0.65f),
  )

private val PakpakDarkColorScheme =
  darkColorScheme(
    primary = PakpakCrimsonBright,
    onPrimary = PakpakPaper,
    primaryContainer = PakpakCrimsonContainerDark,
    onPrimaryContainer = PakpakIvory,
    secondary = PakpakGoldBright,
    onSecondary = PakpakObsidian,
    secondaryContainer = PakpakGoldContainerDark,
    onSecondaryContainer = PakpakGoldBright,
    tertiary = PakpakForestDark,
    onTertiary = PakpakObsidian,
    tertiaryContainer = PakpakForestContainerDark,
    onTertiaryContainer = PakpakOnForestContainerDark,
    error = PakpakErrorDark,
    onError = PakpakObsidian,
    errorContainer = PakpakErrorContainerDark,
    onErrorContainer = PakpakOnErrorContainerDark,
    background = PakpakObsidian,
    onBackground = PakpakInkDark,
    surface = PakpakCharcoal,
    onSurface = PakpakInkDark,
    surfaceVariant = PakpakSurfaceDarkElevated,
    onSurfaceVariant = PakpakMutedDark,
    surfaceContainerLow = PakpakCharcoal,
    surfaceContainer = PakpakSurfaceDarkElevated,
    surfaceContainerHigh = PakpakSurfaceDarkHigh,
    outline = PakpakOutlineDark,
    outlineVariant = PakpakOutlineDark.copy(alpha = 0.7f),
  )

val PakpakShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

object QuotesPakpakThemeTokens {
  val semanticColors: PakpakSemanticColors
    @Composable get() = LocalPakpakSemanticColors.current
}

@Composable
fun QuotesPakpakTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val darkTheme =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalPakpakSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = if (darkTheme) PakpakDarkColorScheme else PakpakLightColorScheme,
      typography = PakpakTypography,
      shapes = PakpakShapes,
      content = content,
    )
  }
}

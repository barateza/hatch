package pw.barateza.hatch.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The shipped identity is SIGNAL: a matte black board, paper-white signal, amber for a degraded
 * carrier and a dry red for faults. Material defaults follow it so any stock component
 * (dialogs, sheets) lands in the same world.
 */
private val DarkScheme =
  darkColorScheme(
    primary = Color(0xFFF1F0EA),
    onPrimary = Color(0xFF101211),
    secondary = Color(0xFFC98A2E),
    tertiary = Color(0xFF8A8C88),
    background = Color(0xFF101211),
    onBackground = Color(0xFFDCDBD5),
    surface = Color(0xFF191C1B),
    onSurface = Color(0xFFF1F0EA),
    surfaceVariant = Color(0xFF232624),
    onSurfaceVariant = Color(0xFFB9B8B2),
    outline = Color(0xFF2F332F),
    error = Color(0xFFD05C4A),
  )

private val LightScheme =
  lightColorScheme(
    primary = Color(0xFF0E6B52),
    onPrimary = Color.White,
    secondary = Color(0xFF5B4BD1),
    tertiary = HatchPalette.Coral,
    background = HatchPalette.Paper,
    onBackground = HatchPalette.GridInk,
    surface = Color(0xFFFBF9F3),
    onSurface = HatchPalette.GridInk,
    surfaceVariant = Color(0xFFE8E4D9),
    onSurfaceVariant = Color(0xFF5A5F52),
    outline = Color(0xFFC9C5B7),
  )

/**
 * Shell theme. The three variant screens are self-contained and may override
 * MaterialTheme locally; this is used by settings, the auth WebView chrome and
 * the prototype dock.
 */
@Composable
fun HatchTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkScheme else LightScheme,
    typography = HatchTypography,
    content = content,
  )
}

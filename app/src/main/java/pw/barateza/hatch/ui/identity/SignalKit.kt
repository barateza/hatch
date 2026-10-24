package pw.barateza.hatch.ui.identity

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import pw.barateza.hatch.R

/**
 * SIGNAL — the shipped identity's design tokens.
 *
 * A carrier board: matte black field, one paper-white conductor line, one grotesque (Archivo)
 * for everything, amber for a degraded or retrying carrier, dry red for a fault. No monospace:
 * addresses, ports and measurements are set in the same face.
 *
 * The shell (settings, the security dialogs) reads these same tokens so the app stays one world.
 */
internal object SignalKit {
  /** The board. */
  val field = Color(0xFF101211)

  /** Signal and display type. */
  val paper = Color(0xFFF1F0EA)

  /** Secondary type: access mode, annotations, hints. */
  val muted = Color(0xFF8A8C88)

  /** Labels that still need to read at arm's length. */
  val mutedStrong = Color(0xFFB9B8B2)

  /** Body copy on the board. */
  val body = Color(0xFFDCDBD5)

  /** Degraded carrier, retrying, attention. */
  val amber = Color(0xFFC98A2E)

  /** Fault only. */
  val fault = Color(0xFFD05C4A)

  /** Hairlines, outlines, the carrier line at rest. */
  val hairline = Color(0xFF2F332F)

  /** Raised fields in the shell (settings inputs). */
  val surface = Color(0xFF191C1B)

  /** Inactive tracks. */
  val track = Color(0xFF232624)

  /** Type on a paper-filled control. */
  val onPaper = field

  /** Accent for selected controls: in this world the accent is paper itself. */
  val accent = paper

  /** The one face. Archivo, three weights. */
  val sans =
    FontFamily(
      Font(
        R.font.archivo,
        FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
      ),
      Font(
        R.font.archivo,
        FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
      ),
      Font(
        R.font.archivo,
        FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
      ),
    )

  /** Body text base: the face, no adornment. */
  val text = TextStyle(fontFamily = sans)

  /** Numerals in readouts and fingerprints. */
  val figures = TextStyle(fontFamily = sans, fontFeatureSettings = "tnum")
}

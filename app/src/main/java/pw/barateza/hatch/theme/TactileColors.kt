package pw.barateza.hatch.theme

import androidx.compose.ui.graphics.Color

/**
 * Tactile colour tokens.
 *
 * The cream/ink/clay material is shared by the main screen, the receipt, the letterpress notices
 * and the security dialogs. Keeping it here stops each surface from re-declaring its own paper and
 * ink; [Muted] is the lowest alpha allowed for informational text on cream (about 5:1).
 */
internal object Tactile {
  val cream = HatchPalette.TactileCream
  val paper = HatchPalette.TactilePaper
  val ink = HatchPalette.TactileInk
  val clay = HatchPalette.TactileClay
  val olive = HatchPalette.TactileOlive

  /** Deepened clay: the raw accent is too pale for small type on cream. */
  val clayInk = Color(0xFF8E4A2F)
  val oliveInk = Color(0xFF3F4632)
  val slip = Color(0xFFF8F1E4)
  val notice = Color(0xFFF6ECDB)
  val warmWhite = Color(0xFFFFF6EA)

  /** Contrast floor for informational text on cream, notice paper and slip. */
  const val Muted = 0.70f
  const val MutedStrong = 0.72f

  val matteFace = listOf(Color(0xFFFAF3E6), Color(0xFFEDE0CA), Color(0xFFD5C2A2))
  val matteRim = listOf(Color(0xFFFBF5E9), HatchPalette.TactilePaper, Color(0xFFD2BE9C))
  val litFace = listOf(Color(0xFFD07E57), Color(0xFFA84E2A), Color(0xFF7E3718))
  val litRim = listOf(Color(0xFFE99068), HatchPalette.TactileClay, Color(0xFF7E3718))
  val thinFace = listOf(Color(0xFF7D8568), Color(0xFF5A6248), Color(0xFF343A29))
  val thinRim = listOf(Color(0xFF98A087), HatchPalette.TactileOlive, Color(0xFF30362A))
  val alertFace = listOf(Color(0xFFF2DEC7), Color(0xFFDDB594), Color(0xFFB08258))
  val alertRim = listOf(Color(0xFFF8EAD6), Color(0xFFDDB594), Color(0xFFB08258))
}

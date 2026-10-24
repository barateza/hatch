package pw.barateza.hatch.theme

/**
 * Named type roles for the Tactile world.
 *
 * Sizes are plain sp values because [pw.barateza.hatch.ui.variant.tactile.MicroLabel] derives its
 * line height from them. Role names describe the job, not the value: the docket, the receipt, the
 * control, and the action labels each keep one size wherever they appear.
 *
 * The main screen's display face is Instrument Serif; body is Inter; metadata, receipt values and
 * action labels are JetBrains Mono. No new family belongs here without a role only it can perform.
 */
internal object TactileType {
  // Display
  const val Display = 46f
  const val DisplayTight = 42f
  const val DisplayCompact = 38f
  const val NoticeTitle = 26f
  const val StampTitle = 23f

  // Body and receipt labels
  const val Subline = 13f
  const val SublineLine = 18.5f
  const val NoticeBody = 13f
  const val NoticeBodyLine = 18f
  const val ReceiptLabel = 15f

  // Endpoint metadata
  const val Host = 13f
  const val AuthMode = 10.5f
  const val Forward = 11f
  const val Network = 10f

  // Printed docket and status
  const val Docket = 10.5f
  const val Meta = 10.5f
  const val ReceiptValue = 11.5f
  const val Caption = 10.5f
  const val Footer = 10f
  const val RetryCaption = 17f
  const val RetryCountdown = 14f
  const val Helper = 14f

  // Masthead and controls
  const val Wordmark = 11f
  const val Micro = 10.5f
  const val Action = 11f
  const val Link = 11f
  const val DialWord = 50f
  const val DialWordTight = 40f
  const val DialWordCompact = 42f
  const val DialHint = 10f

  // Tracking (sp, positive only; the display face keeps its own negative tracking)
  const val TrackingWide = 1.6f
  const val TrackingLabel = 1.4f
  const val TrackingTight = 1.2f
  const val TrackingButton = 1.8f
  const val TrackingWordmark = 2.6f
}

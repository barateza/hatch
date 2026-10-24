package pw.barateza.hatch.ui.identity

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.pow
import pw.barateza.hatch.model.Phase
import pw.barateza.hatch.model.Quality
import pw.barateza.hatch.model.SshAuthMode
import pw.barateza.hatch.model.TunnelMetrics
import pw.barateza.hatch.model.TunnelState
import pw.barateza.hatch.ui.HatchUiState
import pw.barateza.hatch.ui.TunnelActions
import pw.barateza.hatch.ui.common.Fmt
import pw.barateza.hatch.ui.common.rememberReduceMotion

// ---------------------------------------------------------------------------
// SIGNAL — a carrier board.
//
// Matte black field. One paper-white conductor line across the face; the
// integrity of that line is the state of the tunnel. Condensed capitals name
// the state, one sentence says what it means, a mono readout carries the
// measurements, and the control is the board's one switch. No ornament: every
// mark is either the signal or an annotation of it.
// ---------------------------------------------------------------------------

/** The line settles with an exponential ease-out; reduced motion snaps it. */
private val SettleEase = Easing { t -> if (t >= 1f) 1f else 1f - 2f.pow(-10f * t) }

@Composable
fun SignalIdentity(
  state: HatchUiState,
  actions: TunnelActions,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier.fillMaxSize().background(SignalKit.field)) {
    val compact = maxHeight < 900.dp
    val fontScale = LocalDensity.current.fontScale
    // Landscape and very wide windows take the stacked, scrollable board: the portrait frame
    // assumes a phone held upright and must never clip in a 411 dp-high viewport.
    when {
      fontScale > 1.4f -> SignalFlow(state, actions, compact, fontScale)
      maxWidth > maxHeight -> SignalWide(state, actions, compact, fontScale)
      else -> SignalFrame(state, actions, compact, fontScale)
    }
  }
}

/** Portrait: header strip, the carrier field, the readout, the control, the foot. */
@Composable
private fun SignalFrame(
  state: HatchUiState,
  actions: TunnelActions,
  compact: Boolean,
  fontScale: Float,
) {
  val phase = state.tunnel.phase
  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp)
        .padding(top = 14.dp, bottom = 14.dp),
  ) {
    SignalTopBar(onSettings = actions::openSettings)
    Spacer(Modifier.height(18.dp))
    SignalDestination(state, compact)
    // The readout cluster is centred in the board: the two margins are equal and
    // the header and the switch stay pinned to the edges.
    Spacer(Modifier.weight(1f))
    SignalStatus(phase, compact, fontScale, maxLines = 1)
    Spacer(Modifier.height(18.dp))
    SignalSentence(phase, compact)
    Spacer(Modifier.height(20.dp))
    SignalCarrier(phase)
    Spacer(Modifier.height(18.dp))
    SignalMiddle(state, actions, compact)
    Spacer(Modifier.weight(1f))
    SignalControlBand(state, actions, compact)
    Spacer(Modifier.height(14.dp))
    SignalFooter(onCopyNotes = actions::copyDiagnostics)
  }
}

/** Large type or a short window: same board, restacked and allowed to scroll. */
@Composable
private fun SignalFlow(
  state: HatchUiState,
  actions: TunnelActions,
  compact: Boolean,
  fontScale: Float,
) {
  val phase = state.tunnel.phase
  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp)
        .padding(top = 16.dp, bottom = 20.dp),
  ) {
    SignalTopBar(onSettings = actions::openSettings)
    Spacer(Modifier.height(20.dp))
    SignalDestination(state, compact)
    Spacer(Modifier.height(40.dp))
    SignalStatus(phase, compact, fontScale, maxLines = 3)
    Spacer(Modifier.height(18.dp))
    SignalSentence(phase, compact)
    Spacer(Modifier.height(20.dp))
    SignalCarrier(phase)
    Spacer(Modifier.height(18.dp))
    SignalMiddle(state, actions, compact)
    Spacer(Modifier.height(40.dp))
    SignalControlBand(state, actions, compact)
    Spacer(Modifier.height(20.dp))
    SignalFooter(onCopyNotes = actions::copyDiagnostics)
  }
}

/**
 * Wide windows: the board splits into two columns — destination and state on the left, the
 * carrier, readout and the one switch on the right. Both columns are the same board, so nothing
 * floats; the switch keeps the thumb-side position at the bottom of the right column.
 */
@Composable
private fun SignalWide(
  state: HatchUiState,
  actions: TunnelActions,
  compact: Boolean,
  fontScale: Float,
) {
  val phase = state.tunnel.phase
  Column(
    modifier =
      Modifier.fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 32.dp)
        .padding(top = 20.dp, bottom = 20.dp),
  ) {
    SignalTopBar(onSettings = actions::openSettings)
    Spacer(Modifier.height(18.dp))
    Row(Modifier.fillMaxSize()) {
      Column(Modifier.weight(1f)) {
        SignalDestination(state, compact)
        Spacer(Modifier.height(26.dp))
        val cap = if (fontScale > 1.05f) 1.05f / fontScale else 1f
        SignalStatus(phase, compact, fontScale, maxLines = 2)
        Spacer(Modifier.height(12.dp))
        SignalSentence(phase, compact)
      }
      Spacer(Modifier.width(40.dp))
      Column(Modifier.weight(1f)) {
        SignalCarrier(phase)
        Spacer(Modifier.height(16.dp))
        SignalMiddle(state, actions, compact)
        Spacer(Modifier.weight(1f))
        SignalControlBand(state, actions, compact)
        Spacer(Modifier.height(14.dp))
        SignalFooter(onCopyNotes = actions::copyDiagnostics)
      }
    }
  }
}

// ---------------------------------------------------------------------------
// Header strip
// ---------------------------------------------------------------------------

@Composable
private fun SignalTopBar(onSettings: () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "HATCH",
      color = SignalKit.paper,
      fontFamily = SignalKit.sans,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 19.sp,
      letterSpacing = 1.2.sp,
    )
    Row(
      modifier =
        Modifier
          .heightIn(min = 48.dp)
          .clickable(role = Role.Button, onClickLabel = "Open settings", onClick = onSettings)
          .padding(horizontal = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "SETTINGS",
        color = SignalKit.muted,
        fontFamily = SignalKit.sans,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.8.sp,
      )
    }
  }
}

/** The destination: host, access mode, and the forward pair. */
@Composable
private fun SignalDestination(state: HatchUiState, compact: Boolean) {
  val config = state.config
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Bottom,
  ) {
    Text(
      text = config.endpointLabel,
      modifier = Modifier.weight(1f, fill = false),
      color = SignalKit.paper,
      fontFamily = SignalKit.sans,
      fontSize = 13.sp,
      lineHeight = 17.sp,
      letterSpacing = 0.2.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(Modifier.width(16.dp))
    Text(
      text = state.tunnel.networkType.uppercase(),
      color = SignalKit.muted,
      fontFamily = SignalKit.sans,
      fontSize = 11.sp,
      lineHeight = 14.sp,
      letterSpacing = 1.0.sp,
      maxLines = 1,
    )
  }
  Spacer(Modifier.height(5.dp))
  Text(
    text = accessLine(config.useCloudflareAccess, config.authMode),
    color = SignalKit.paper.copy(alpha = 0.7f),
    fontFamily = SignalKit.sans,
    fontSize = 15.sp,
    lineHeight = 19.sp,
    letterSpacing = 0.2.sp,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
  Spacer(Modifier.height(6.dp))
  Text(
    text = config.forwardLabel,
    color = SignalKit.muted,
    fontFamily = SignalKit.sans,
    fontSize = if (compact) 11.sp else 11.5.sp,
    lineHeight = 15.sp,
    letterSpacing = 0.2.sp,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

private fun accessLine(cloudflareAccess: Boolean, authMode: SshAuthMode): String =
  when {
    cloudflareAccess -> "Cloudflare Access · email code"
    authMode == SshAuthMode.PASSWORD -> "Direct SSH · password"
    else -> "Direct SSH · key"
  }

// ---------------------------------------------------------------------------
// The state: one word, one sentence
// ---------------------------------------------------------------------------

@Composable
private fun SignalStatus(phase: Phase, compact: Boolean, fontScale: Float, maxLines: Int) {
  // Display type: cap its scaling so the longest word never breaks the margin.
  val cap = if (fontScale > 1.05f) 1.05f / fontScale else 1f
  val size = (if (compact) 62f else 66f) * cap
  Text(
    text = statusWord(phase),
    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    color = statusColor(phase),
    fontFamily = SignalKit.sans,
    fontWeight = FontWeight.SemiBold,
    fontSize = size.sp,
    lineHeight = (size * 0.94f).sp,
    letterSpacing = (-1.4f * cap).sp,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
  )
}

private fun statusWord(phase: Phase): String =
  when (phase) {
    Phase.IDLE -> "IDLE"
    Phase.CHECKING -> "CHECK"
    Phase.NEEDS_AUTH -> "AUTH"
    Phase.NEEDS_HOST_KEY -> "HOLD"
    Phase.AUTHENTICATING -> "VERIFY"
    Phase.CONNECTING -> "LINK"
    Phase.CONNECTED -> "LIVE"
    Phase.DEGRADED -> "DEGRADED"
    Phase.RETRYING -> "RETRY"
    Phase.WAITING_FOR_NETWORK -> "OFFLINE"
    Phase.STOPPING -> "CLOSING"
    Phase.ERROR -> "ERROR"
  }

private fun statusColor(phase: Phase): Color =
  when (phase) {
    Phase.DEGRADED, Phase.RETRYING -> SignalKit.amber
    Phase.ERROR -> SignalKit.fault
    else -> SignalKit.paper
  }

@Composable
private fun SignalSentence(phase: Phase, compact: Boolean) {
  Text(
    text = sentence(phase),
    modifier = Modifier.fillMaxWidth(),
    color = SignalKit.paper.copy(alpha = 0.82f),
    fontFamily = SignalKit.sans,
    fontSize = 17.sp,
    lineHeight = 23.sp,
    letterSpacing = 0.1.sp,
    maxLines = if (compact) 2 else 3,
    overflow = TextOverflow.Ellipsis,
  )
}

private fun sentence(phase: Phase): String =
  when (phase) {
    Phase.IDLE -> "The local forward is closed."
    Phase.CHECKING -> "Checking the endpoint and the access token."
    Phase.NEEDS_AUTH -> "The edge requires a browser sign-in."
    Phase.NEEDS_HOST_KEY -> "Host key not verified."
    Phase.AUTHENTICATING -> "Validating the sign-in with the edge."
    Phase.CONNECTING -> "Bringing the carrier up."
    Phase.CONNECTED -> "Carrier up. The local forward is open."
    Phase.DEGRADED -> "Carrier degraded. The forward is still held."
    Phase.RETRYING -> "The line dropped. Re-dialling."
    Phase.WAITING_FOR_NETWORK -> "No network. Waiting for a link."
    Phase.STOPPING -> "Releasing the local port."
    Phase.ERROR -> "The carrier could not be established."
  }

// ---------------------------------------------------------------------------
// The carrier line
// ---------------------------------------------------------------------------

private enum class CarrierShape {
  SHORT,
  HALF,
  LONG,
  FULL,
  DASHED,
  BROKEN,
}

private fun carrierShape(phase: Phase): CarrierShape =
  when (phase) {
    Phase.IDLE -> CarrierShape.SHORT
    Phase.CHECKING -> CarrierShape.HALF
    Phase.NEEDS_AUTH -> CarrierShape.SHORT
    Phase.NEEDS_HOST_KEY -> CarrierShape.SHORT
    Phase.AUTHENTICATING -> CarrierShape.HALF
    Phase.CONNECTING -> CarrierShape.LONG
    Phase.CONNECTED -> CarrierShape.FULL
    Phase.DEGRADED -> CarrierShape.FULL
    Phase.RETRYING -> CarrierShape.DASHED
    Phase.WAITING_FOR_NETWORK -> CarrierShape.SHORT
    Phase.STOPPING -> CarrierShape.HALF
    Phase.ERROR -> CarrierShape.BROKEN
  }

private fun carrierColor(phase: Phase): Color =
  when (phase) {
    Phase.DEGRADED, Phase.RETRYING -> SignalKit.amber
    Phase.ERROR -> SignalKit.fault
    else -> SignalKit.paper
  }

/** The signature: a one-pixel conductor. Its reach and continuity are the state. */
@Composable
private fun SignalCarrier(phase: Phase) {
  val reduceMotion = rememberReduceMotion()
  val target = carrierReach(phase)
  val reach = remember { Animatable(target) }
  LaunchedEffect(phase, reduceMotion) {
    if (reduceMotion) {
      reach.snapTo(target)
    } else {
      reach.animateTo(target, tween(durationMillis = 520, easing = SettleEase))
    }
  }
  Canvas(Modifier.fillMaxWidth().height(3.dp)) {
    val y = 1.5.dp.toPx()
    val w = size.width
    val s = reach.value.coerceIn(0f, 1f)
    val color = carrierColor(phase)
    val stroke = 1.5.dp.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()), 0f)
    fun segment(from: Float, to: Float, dashed: Boolean = false) {
      if (to > from) {
        drawLine(
          color = color,
          start = Offset(from, y),
          end = Offset(to, y),
          strokeWidth = stroke,
          pathEffect = if (dashed) dash else null,
        )
      }
    }
    when (carrierShape(phase)) {
      CarrierShape.DASHED -> segment(0f, w * s, dashed = true)
      CarrierShape.BROKEN -> {
        segment(0f, w * 0.33f * s)
        segment(w - w * 0.33f * s, w)
      }
      else -> segment(0f, w * s)
    }
  }
}

/** How far the conductor runs, as a fraction of the board's width. */
private fun carrierReach(phase: Phase): Float =
  when (carrierShape(phase)) {
    CarrierShape.SHORT -> 0.22f
    CarrierShape.HALF -> 0.48f
    CarrierShape.LONG -> 0.72f
    CarrierShape.FULL, CarrierShape.DASHED, CarrierShape.BROKEN -> 1f
  }

// ---------------------------------------------------------------------------
// Readout / notice (the middle of the board)
// ---------------------------------------------------------------------------

@Composable
private fun SignalMiddle(state: HatchUiState, actions: TunnelActions, compact: Boolean) {
  val tunnel = state.tunnel
  when (tunnel.phase) {
    Phase.NEEDS_AUTH -> AuthNotice()
    Phase.ERROR -> ErrorNotice(state)
    Phase.RETRYING -> RetryNotice(tunnel)
    else -> {
      SignalReadout(tunnel, state.nowMillis, compact)
      if (tunnel.isLive) {
        Spacer(Modifier.height(18.dp))
        LocalAddressRow(tunnel, compact, actions::openLocalUrl)
      }
    }
  }
}

@Composable
private fun SignalReadout(tunnel: TunnelState, nowMillis: Long, compact: Boolean) {
  val uptime =
    if (tunnel.isLive) {
      (nowMillis - (tunnel.connectedAtMillis ?: nowMillis)).coerceAtLeast(0L)
    } else {
      0L
    }
  // At rest the board shows three values; quality only joins when it is measured.
  val showQuality = tunnel.phase != Phase.IDLE
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ReadoutValue(sessionValue(tunnel, uptime))
    ReadoutValue(Fmt.rtt(tunnel.metrics.rttMs))
    ReadoutValue(traffic(tunnel.metrics), Modifier.weight(1f, fill = false))
    if (showQuality) {
      ReadoutValue(qualityValue(tunnel.quality), Modifier.weight(1f, fill = false))
    }
  }
}

private fun qualityValue(quality: Quality): String =
  if (quality == Quality.UNKNOWN) "—" else Fmt.qualityLabel(quality).uppercase()

@Composable
private fun ReadoutValue(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    modifier = modifier,
    color = SignalKit.paper,
    fontFamily = SignalKit.sans,
    fontSize = 14.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.1.sp,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

private fun sessionValue(tunnel: TunnelState, uptimeMillis: Long): String =
  when {
    tunnel.isLive && uptimeMillis > 0L -> Fmt.clockDuration(uptimeMillis)
    tunnel.isLive -> "00:00"
    tunnel.lastSessionMs > 0L -> Fmt.duration(tunnel.lastSessionMs)
    else -> "—"
  }

private fun traffic(metrics: TunnelMetrics): String =
  if (metrics.bytesDown <= 0L && metrics.bytesUp <= 0L) {
    "—"
  } else {
    "↓ ${Fmt.bytes(metrics.bytesDown)} ↑ ${Fmt.bytes(metrics.bytesUp)}"
  }

/** Once live, the local address is the one thing worth opening; it is a link, not a control. */
@Composable
private fun LocalAddressRow(tunnel: TunnelState, compact: Boolean, onOpen: () -> Unit) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clickable(
          role = Role.Button,
          onClickLabel = "Open the local address in the browser",
          onClick = onOpen,
        )
        .padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = tunnel.localUrl,
      modifier = Modifier.weight(1f),
      color = SignalKit.paper,
      fontFamily = SignalKit.sans,
      fontSize = if (compact) 13.sp else 14.sp,
      lineHeight = 17.sp,
      letterSpacing = 0.2.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(Modifier.width(12.dp))
    Text(
      text = "OPEN IN BROWSER",
      color = SignalKit.muted,
      fontFamily = SignalKit.sans,
      fontSize = 11.sp,
      lineHeight = 14.sp,
      letterSpacing = 1.0.sp,
      maxLines = 1,
    )
  }
}

@Composable
private fun AuthNotice() {
  NoticeLabel("BROWSER SIGN-IN", SignalKit.muted)
  Spacer(Modifier.height(8.dp))
  Text(
    text = "Continue to open the edge sign-in. The edge sends a one-time code by email.",
    color = SignalKit.paper.copy(alpha = 0.82f),
    fontFamily = SignalKit.sans,
    fontSize = 15.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp,
    maxLines = 3,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun ErrorNotice(state: HatchUiState) {
  val error = state.tunnel.error
  NoticeLabel(
    text = "FAULT · " + (error?.kind?.name?.replace('_', ' ') ?: "UNKNOWN"),
    color = SignalKit.fault,
  )
  Spacer(Modifier.height(8.dp))
  Text(
    text = (error?.title ?: "Connection failed").uppercase(),
    color = SignalKit.paper,
    fontFamily = SignalKit.sans,
    fontWeight = FontWeight.SemiBold,
    fontSize = 20.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.4.sp,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
  )
  Spacer(Modifier.height(5.dp))
  Text(
    text =
      error?.detail
        ?: "The tunnel stopped before the carrier came up. Try again, or check the endpoint in settings.",
    color = SignalKit.paper.copy(alpha = 0.78f),
    fontFamily = SignalKit.sans,
    fontSize = 15.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp,
    maxLines = 3,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun RetryNotice(tunnel: TunnelState) {
  Text(
    text =
      "Attempt ${tunnel.attempt} of ${tunnel.maxAttempts} · delay ${Fmt.countdown(tunnel.retryDelayMs)} · next ${Fmt.countdown(tunnel.retryRemainingMs)}",
    color = SignalKit.paper.copy(alpha = 0.82f),
    fontFamily = SignalKit.sans,
    fontSize = 15.sp,
    lineHeight = 20.sp,
    letterSpacing = 0.1.sp,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun NoticeLabel(text: String, color: Color) {
  Text(
    text = text,
    color = color,
    fontFamily = SignalKit.sans,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.1.sp,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

// ---------------------------------------------------------------------------
// The control: the board's one switch
// ---------------------------------------------------------------------------

private class SignalControlRow(
  val label: String,
  val hint: String,
  val actionLabel: String,
  val enabled: Boolean,
  val filled: Boolean,
  val onClick: () -> Unit,
)

private fun signalControlRow(state: HatchUiState, actions: TunnelActions): SignalControlRow {
  val tunnel = state.tunnel
  val phase = tunnel.phase
  val error = tunnel.error
  val local = tunnel.localUrl.removePrefix("http://").removePrefix("https://")
  return when (phase) {
    Phase.NEEDS_AUTH ->
      SignalControlRow("CONTINUE", "", "Continue in the browser", true, false, actions::reauthenticate)
    Phase.ERROR ->
      if (error?.retryable != false) {
        SignalControlRow("RETRY", "", "Retry the connection", true, false, actions::retryNow)
      } else {
        SignalControlRow("SETTINGS", "", "Open settings", true, false, actions::openSettings)
      }
    Phase.RETRYING ->
      SignalControlRow(
        "RETRY",
        Fmt.countdown(tunnel.retryRemainingMs).uppercase(),
        "Retry now",
        true,
        false,
        actions::retryNow,
      )
    Phase.CONNECTED, Phase.DEGRADED ->
      SignalControlRow("CLOSE", local, "Close the local forward", tunnel.canToggle, true, actions::toggleTunnel)
    // While the carrier is coming up, the honest action is to stop it, not to open again.
    Phase.CHECKING, Phase.AUTHENTICATING, Phase.CONNECTING, Phase.WAITING_FOR_NETWORK ->
      SignalControlRow("STOP", local, "Stop the connection", tunnel.canToggle, false, actions::toggleTunnel)
    Phase.STOPPING ->
      SignalControlRow("CLOSE", local, "Close the local forward", false, false, actions::toggleTunnel)
    else ->
      SignalControlRow("OPEN", local, "Open the local forward", tunnel.canToggle, false, actions::toggleTunnel)
  }
}

@Composable
private fun SignalControlBand(state: HatchUiState, actions: TunnelActions, compact: Boolean) {
  val spec = signalControlRow(state, actions)
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val background =
    when {
      !spec.enabled -> Color.Transparent
      spec.filled -> if (pressed) SignalKit.paper.copy(alpha = 0.86f) else SignalKit.paper
      pressed -> SignalKit.paper.copy(alpha = 0.10f)
      else -> Color.Transparent
    }
  val foreground =
    when {
      !spec.enabled -> SignalKit.paper.copy(alpha = 0.32f)
      spec.filled -> SignalKit.field
      else -> SignalKit.paper
    }
  val hintColor =
    when {
      !spec.enabled -> SignalKit.paper.copy(alpha = 0.28f)
      spec.filled -> SignalKit.field.copy(alpha = 0.62f)
      else -> SignalKit.muted
    }
  val borderColor =
    when {
      !spec.enabled -> SignalKit.paper.copy(alpha = 0.22f)
      spec.filled -> SignalKit.paper
      else -> SignalKit.paper.copy(alpha = 0.85f)
    }
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(68.dp)
        .background(background)
        .border(1.dp, borderColor)
        .clickable(
          interactionSource = interaction,
          indication = null,
          enabled = spec.enabled,
          role = Role.Button,
          onClickLabel = spec.actionLabel,
          onClick = spec.onClick,
        )
        .padding(horizontal = if (compact) 16.dp else 18.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = spec.label,
      color = foreground,
      fontFamily = SignalKit.sans,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.6.sp,
      maxLines = 1,
    )
    if (spec.hint.isNotEmpty()) {
      Spacer(Modifier.width(12.dp))
      Text(
        text = spec.hint,
        color = hintColor,
        fontFamily = SignalKit.sans,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.2.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

// ---------------------------------------------------------------------------
// Foot
// ---------------------------------------------------------------------------

@Composable
private fun SignalFooter(onCopyNotes: () -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "Hatch 0.4.0",
      color = SignalKit.muted,
      fontFamily = SignalKit.sans,
      fontSize = 12.sp,
      lineHeight = 15.sp,
      letterSpacing = 0.4.sp,
      maxLines = 1,
    )
    Row(
      modifier =
        Modifier
          .heightIn(min = 48.dp)
          .clickable(
            role = Role.Button,
            onClickLabel = "Copy diagnostic notes",
            onClick = onCopyNotes,
          )
          .padding(horizontal = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "COPY NOTES",
        color = SignalKit.muted,
        fontFamily = SignalKit.sans,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 1.0.sp,
        maxLines = 1,
      )
    }
  }
}

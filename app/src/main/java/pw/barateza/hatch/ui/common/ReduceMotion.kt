package pw.barateza.hatch.ui.common

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * True when the user has switched animations off in system settings.
 *
 * Compose's animation APIs do not read the animator duration scale themselves, so the few
 * decorative motions on the tactile screen opt out here. The observer keeps the value live when
 * the setting changes while Hatch is open.
 */
@Composable
fun rememberReduceMotion(): Boolean {
  val context = LocalContext.current
  var reduceMotion by remember(context) { mutableStateOf(context.reduceMotion()) }
  DisposableEffect(context) {
    val observer =
      object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
          reduceMotion = context.reduceMotion()
        }
      }
    context.contentResolver.registerContentObserver(
      Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
      false,
      observer,
    )
    onDispose { context.contentResolver.unregisterContentObserver(observer) }
  }
  return reduceMotion
}

private fun Context.reduceMotion(): Boolean =
  Settings.Global.getFloat(
    contentResolver,
    Settings.Global.ANIMATOR_DURATION_SCALE,
    1f,
  ) == 0f

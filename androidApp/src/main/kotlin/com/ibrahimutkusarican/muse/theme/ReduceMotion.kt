package com.ibrahimutkusarican.muse.theme

import android.content.ContentResolver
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

/** Follows the system setting "Remove animations", also while the app is open. */
@Composable
internal fun animationsAreOff(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var isOff by remember(resolver) { mutableStateOf(resolver.animationsAreOff()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                isOff = resolver.animationsAreOff()
            }
        }
        val setting = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        resolver.registerContentObserver(setting, false, observer)
        isOff = resolver.animationsAreOff() // it may have changed before the observer was there
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return isOff
}

private fun ContentResolver.animationsAreOff() =
    Settings.Global.getFloat(this, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

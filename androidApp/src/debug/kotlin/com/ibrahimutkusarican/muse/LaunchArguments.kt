package com.ibrahimutkusarican.muse

import android.content.Context
import android.content.Intent
import coil3.ColorImage
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.decode.DataSource
import coil3.request.SuccessResult
import org.koin.core.context.loadKoinModules

/**
 * What a debug build can be started with. Call it before the first screen, because the screens ask Koin for the museum.
 *
 * `fakeMuseum`: no network, six made-up works. It lasts until the process ends.
 */
@OptIn(DelicateCoilApi::class)
internal fun Context.applyLaunchArguments(intent: Intent) {
    if (!intent.getBooleanExtra("fakeMuseum", false)) return
    loadKoinModules(fakeMuseumModule())
    SingletonImageLoader.setUnsafe(fakeImageLoader(this))
}

/** Every image is one plain color. */
internal fun fakeImageLoader(context: Context): ImageLoader = ImageLoader.Builder(context)
    .components { add { SuccessResult(ColorImage(IMAGE_COLOR, 40, 30), it.request, DataSource.MEMORY) } }
    .build()

private const val IMAGE_COLOR = 0xFF3F6EB5.toInt()

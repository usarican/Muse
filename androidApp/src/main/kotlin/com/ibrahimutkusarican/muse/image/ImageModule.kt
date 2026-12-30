package com.ibrahimutkusarican.muse.image

import android.content.Context
import androidx.compose.foundation.layout.size
import coil3.EventListener
import coil3.ImageLoader
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

val imageModule: Module = module {
    single<ImageCache> {
        val context = androidContext()
        CoilImageCache(diskCache = { context.imageLoader.diskCache }) { url ->
            val request = ImageRequest.Builder(context)
                .data(url)
                .size(1) // only the file is wanted, so no memory for a large picture
                .memoryCachePolicy(CachePolicy.DISABLED)
                .build()
            context.imageLoader.execute(request)
        }
    }
}

/**
 * Coil also saves an answer such as "503" and would read it again at the next try. So an image that failed is
 * forgotten.
 */
internal fun museImageLoader(context: Context): ImageLoader = ImageLoader.Builder(context)
    .eventListener(
        object : EventListener() {
            override fun onError(request: ImageRequest, result: ErrorResult) {
                val url = request.data as? String ?: return
                context.imageLoader.diskCache?.remove(url)
            }
        },
    )
    .build()

package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import com.ibrahimutkusarican.muse.core.ai.FakeArtGuide
import com.ibrahimutkusarican.muse.core.domain.AppInfo
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSBundle
import kotlin.experimental.ExperimentalNativeApi

/** Call once at launch. T19 adds the Swift `ArtGuide` as a parameter. */
fun initKoin() {
    startKoin {
        modules(sharedModules() + iosModule)
    }
}

/** The iOS half of [sharedModules]. */
private val iosModule: Module = module {
    single { appInfo() }
    // Until T19 brings the real one.
    single<ArtGuide> { CheckedArtGuide(FakeArtGuide()) }
    // Until T17 brings the one of the image library.
    single<ImageCache> { NoImageCache }
}

private object NoImageCache : ImageCache {
    override suspend fun size(keep: Set<String>) = 0L
    override suspend fun clear(keep: Set<String>) = Unit
    override suspend fun save(urls: Set<String>) = Unit
}

@OptIn(ExperimentalNativeApi::class)
private fun appInfo() = AppInfo(
    version = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "",
    isDebug = Platform.isDebugBinary,
)

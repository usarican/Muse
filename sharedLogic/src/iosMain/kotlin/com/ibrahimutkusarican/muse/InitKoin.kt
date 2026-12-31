package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import com.ibrahimutkusarican.muse.core.ai.FakeArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.domain.AppInfo
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import com.ibrahimutkusarican.muse.core.domain.keepFavoriteImages
import kotlin.experimental.ExperimentalNativeApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import platform.Foundation.NSBundle

/** Call once at launch. T19 adds the Swift `ArtGuide` as a parameter. */
fun initKoin(imageCache: ImageCache) {
    startKoin {
        modules(sharedModules() + iosModule(imageCache))
    }
}

/** Favorites open offline with their images. Call once at launch, after [initKoin]. It runs as long as the app. */
fun startKeepingFavoriteImages() {
    val koin = KoinPlatform.getKoin()
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch { keepFavoriteImages(koin.get(), koin.get()) }
}

/** The iOS half of [sharedModules]. */
private fun iosModule(imageCache: ImageCache): Module = module {
    single { appInfo() }
    // Until T19 brings the real one there is no Guide on iOS, only the Demo Guide of debug builds.
    single<ArtGuide> { CheckedArtGuide(FakeArtGuide(GuideAvailability.Unsupported)) }
    single<ImageCache> { imageCache }
}

@OptIn(ExperimentalNativeApi::class)
private fun appInfo() = AppInfo(
    version = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "",
    isDebug = Platform.isDebugBinary,
)

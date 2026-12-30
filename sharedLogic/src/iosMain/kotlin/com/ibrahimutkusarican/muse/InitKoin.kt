package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import com.ibrahimutkusarican.muse.core.ai.FakeArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.domain.AppInfo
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
    // Until T19 brings the real one there is no Guide on iOS, only the Demo Guide of debug builds.
    single<ArtGuide> { CheckedArtGuide(FakeArtGuide(GuideAvailability.Unsupported)) }
}

@OptIn(ExperimentalNativeApi::class)
private fun appInfo() = AppInfo(
    version = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "",
    isDebug = Platform.isDebugBinary,
)

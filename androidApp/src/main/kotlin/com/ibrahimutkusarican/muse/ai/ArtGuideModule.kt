package com.ibrahimutkusarican.muse.ai

import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import org.koin.core.module.Module
import org.koin.dsl.module

/** The Android half of `sharedModules()`. One instance, so every screen sees the same download. */
val artGuideModule: Module = module {
    single<ArtGuide> { CheckedArtGuide(MlKitArtGuide(GeminiNano())) }
}

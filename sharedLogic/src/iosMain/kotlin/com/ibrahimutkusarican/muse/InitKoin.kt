package com.ibrahimutkusarican.muse

import org.koin.core.context.startKoin

/** Call once at launch. T19 adds the Swift `ArtGuide` as a parameter. */
fun initKoin() {
    startKoin {
        modules(sharedModules())
    }
}

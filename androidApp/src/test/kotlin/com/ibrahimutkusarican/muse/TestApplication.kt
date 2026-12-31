package com.ibrahimutkusarican.muse

import android.app.Application
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.FakeArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.image.imageModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** The real app without a network and without a model. Robolectric makes a new one, with empty storage, for each test. */
class TestApplication : Application() {
    @OptIn(DelicateCoilApi::class)
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TestApplication)
            modules(
                sharedModules() + fakeMuseumModule() + imageModule + appModule + module {
                    single<ArtGuide> { FakeArtGuide(GuideAvailability.Unsupported) }
                },
            )
        }
        SingletonImageLoader.setUnsafe(fakeImageLoader(this))
    }

    override fun onTerminate() {
        stopKoin()
        super.onTerminate()
    }
}

package com.ibrahimutkusarican.muse

import android.app.Application
import coil3.ColorImage
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.decode.DataSource
import coil3.request.SuccessResult
import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.FakeArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.network.ArtworkApi
import com.ibrahimutkusarican.muse.image.imageModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** The real app without a network and without a model. Robolectric makes a new one, with empty storage, for each test. */
class TestApplication : Application() {
    val museum = FakeMuseum()

    @OptIn(DelicateCoilApi::class)
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TestApplication)
            modules(
                sharedModules() + imageModule + appModule + module {
                    single<ArtworkApi> { museum }
                    single<ArtGuide> { FakeArtGuide(GuideAvailability.Unsupported) }
                },
            )
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(this)
                .components {
                    add {
                        SuccessResult(
                            ColorImage(width = 40, height = 30),
                            it.request,
                            DataSource.MEMORY,
                        )
                    }
                }
                .build(),
        )
    }

    override fun onTerminate() {
        stopKoin()
        super.onTerminate()
    }
}

package com.ibrahimutkusarican.muse

import android.app.Application
import coil3.SingletonImageLoader
import com.ibrahimutkusarican.muse.ai.artGuideModule
import com.ibrahimutkusarican.muse.core.domain.keepFavoriteImages
import com.ibrahimutkusarican.muse.image.imageModule
import com.ibrahimutkusarican.muse.image.museImageLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MuseApplication : Application() {

    /** Lives as long as the app, so nothing cancels it. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MuseApplication)
            modules(sharedModules() + artGuideModule + imageModule + appModule)
        }
        SingletonImageLoader.setSafe(::museImageLoader)
        scope.launch { keepFavoriteImages(get(), get()) }
    }
}

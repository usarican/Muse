package com.ibrahimutkusarican.muse

import android.app.Application
import com.ibrahimutkusarican.muse.ai.artGuideModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MuseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MuseApplication)
            modules(sharedModules() + artGuideModule + appModule)
        }
    }
}

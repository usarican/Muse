package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.AppInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

/** Needs an [AppInfo] and the platform's own [ArtGuide], inside [CheckedArtGuide], from each app. */
val aiModule: Module = module {
    single {
        SwitchedArtGuide(
            device = get(),
            demo = if (get<AppInfo>().isDebug) demoGuide() else null,
            settings = get(),
            // Lives as long as the app.
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        )
    }
}

/** Starts before its download, so the demo shows that too. */
private fun demoGuide() = CheckedArtGuide(FakeArtGuide(GuideAvailability.Downloading(0f)))

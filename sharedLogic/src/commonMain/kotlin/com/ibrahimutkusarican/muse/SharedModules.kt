package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.aiModule
import com.ibrahimutkusarican.muse.core.data.dataModule
import com.ibrahimutkusarican.muse.core.database.databaseModule
import com.ibrahimutkusarican.muse.core.network.ArtworkApi
import com.ibrahimutkusarican.muse.core.network.FakeMuseum
import com.ibrahimutkusarican.muse.core.network.networkModule
import com.ibrahimutkusarican.muse.presentation.presentationModule
import org.koin.core.module.Module
import org.koin.dsl.module

/** Every Koin module that both apps need. Each platform adds its own `ArtGuide`. */
fun sharedModules(): List<Module> = listOf(
    networkModule,
    databaseModule,
    dataModule,
    aiModule,
    presentationModule,
)

/** Load it after [sharedModules] to replace the museum with [FakeMuseum]. For UI tests and debug builds. */
fun fakeMuseumModule(): Module = module {
    single<ArtworkApi> { FakeMuseum() }
}

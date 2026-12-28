package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.aiModule
import com.ibrahimutkusarican.muse.core.data.dataModule
import com.ibrahimutkusarican.muse.core.database.databaseModule
import com.ibrahimutkusarican.muse.core.network.networkModule
import com.ibrahimutkusarican.muse.presentation.presentationModule
import org.koin.core.module.Module

/** Every Koin module that both apps need. Each platform adds its own `ArtGuide`. */
fun sharedModules(): List<Module> = listOf(
    networkModule,
    databaseModule,
    dataModule,
    aiModule,
    presentationModule,
)

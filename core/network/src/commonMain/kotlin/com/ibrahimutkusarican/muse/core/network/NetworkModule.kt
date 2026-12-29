package com.ibrahimutkusarican.muse.core.network

import org.koin.core.module.Module
import org.koin.dsl.module

val networkModule: Module = module {
    // One client for the whole app: it owns the connection pool.
    single<ArtworkApi> { KtorArtworkApi(museHttpClient(platformEngine())) }
}

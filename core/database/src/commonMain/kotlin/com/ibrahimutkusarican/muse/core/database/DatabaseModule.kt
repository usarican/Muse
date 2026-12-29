package com.ibrahimutkusarican.muse.core.database

import androidx.room3.RoomDatabase
import org.koin.core.module.Module
import org.koin.core.scope.Scope
import org.koin.dsl.module

val databaseModule: Module = module {
    single { databaseBuilder().buildMuseDatabase() }
    single { get<MuseDatabase>().workDao() }
    single { get<MuseDatabase>().pageDao() }
    single { get<MuseDatabase>().favoriteDao() }
    single { get<MuseDatabase>().recentSearchDao() }
    single { get<MuseDatabase>().todaysPickDao() }
}

/** Each platform decides where the file lives. */
internal expect fun Scope.databaseBuilder(): RoomDatabase.Builder<MuseDatabase>

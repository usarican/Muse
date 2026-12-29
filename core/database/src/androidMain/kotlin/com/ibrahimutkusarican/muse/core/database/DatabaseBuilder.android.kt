package com.ibrahimutkusarican.muse.core.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import org.koin.core.scope.Scope

internal actual fun Scope.databaseBuilder(): RoomDatabase.Builder<MuseDatabase> =
    Room.databaseBuilder(get<Context>(), DATABASE_NAME)

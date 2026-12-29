package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.scope.Scope
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** Application Support: backed up, and not shown to the user as a document. */
@OptIn(ExperimentalForeignApi::class)
internal actual fun Scope.databaseBuilder(): RoomDatabase.Builder<MuseDatabase> {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val path = checkNotNull(directory?.path) { "No Application Support directory" }
    return Room.databaseBuilder("$path/$DATABASE_NAME")
}

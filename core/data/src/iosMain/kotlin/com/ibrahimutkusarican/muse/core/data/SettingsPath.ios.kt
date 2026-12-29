package com.ibrahimutkusarican.muse.core.data

import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.scope.Scope
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** Next to the database. */
@OptIn(ExperimentalForeignApi::class)
internal actual fun Scope.settingsPath(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    val path = checkNotNull(directory?.path) { "No Application Support directory" }
    return "$path/$SETTINGS_FILE_NAME"
}

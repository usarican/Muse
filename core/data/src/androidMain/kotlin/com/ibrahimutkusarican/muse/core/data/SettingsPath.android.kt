package com.ibrahimutkusarican.muse.core.data

import android.content.Context
import org.koin.core.scope.Scope

internal actual fun Scope.settingsPath(): String =
    get<Context>().filesDir.resolve("datastore/$SETTINGS_FILE_NAME").absolutePath

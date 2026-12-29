package com.ibrahimutkusarican.muse

import android.content.Context
import android.content.pm.ApplicationInfo
import com.ibrahimutkusarican.muse.core.domain.AppInfo
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {
    single { appInfo(androidContext()) }
}

private fun appInfo(context: Context) = AppInfo(
    version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty(),
    isDebug = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0,
)

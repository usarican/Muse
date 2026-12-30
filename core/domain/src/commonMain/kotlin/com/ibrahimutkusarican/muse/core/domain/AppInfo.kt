package com.ibrahimutkusarican.muse.core.domain

/** What only the platform knows about this build. */
data class AppInfo(
    /** Such as "1.0". */
    val version: String,
    /** Debug builds show the Demo Guide switch. */
    val isDebug: Boolean,
)

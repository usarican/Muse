package com.ibrahimutkusarican.muse

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

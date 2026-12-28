package com.ibrahimutkusarican.muse.core.domain

/** What a search sentence asks for. "calm blue paintings of water": mood calm, color blue, subject water. */
data class SearchIntent(
    val color: String? = null,
    val mood: String? = null,
    val subject: String? = null,
    val period: String? = null,
    val keywords: List<String> = emptyList(),
)

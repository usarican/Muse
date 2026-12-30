package com.ibrahimutkusarican.muse.presentation

/** What fills a screen. */
sealed interface Content {
    data object Loading : Content
    data object Ready : Content

    /** Always comes with "Try again". */
    data class Error(val error: UiText) : Content
}

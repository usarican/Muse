package com.ibrahimutkusarican.muse.presentation.settings

import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.domain.ThemeMode

data class SettingsState(
    /** False until the saved settings were read. Until then the values below are only the defaults. */
    val isLoaded: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.System,
    val isGuideEnabled: Boolean = true,
    /** False disables the switch and shows the reason. True until the device was asked. */
    val isGuideSupported: Boolean = true,
    /** `Unsupported` also while the Guide is turned off. */
    val guide: GuideAvailability = GuideAvailability.Unsupported,
    /** Null if it cannot be read. Each platform writes it in its own way, such as "42 MB". */
    val cacheSizeInBytes: Long? = null,
    /** Only in debug builds. */
    val isDemoGuideVisible: Boolean = false,
    val isDemoGuideOn: Boolean = false,
    val version: String = "",
)

enum class SettingsLink { MuseumApi, Licenses, SourceCode }

sealed interface SettingsIntent {
    /** Send it whenever the screen comes up: images that were loaded since then change the cache size. */
    data object RefreshCacheSize : SettingsIntent
    data class SetTheme(val mode: ThemeMode) : SettingsIntent
    data class SetGuideEnabled(val isEnabled: Boolean) : SettingsIntent
    data class SetDemoGuide(val isOn: Boolean) : SettingsIntent

    /** After a failed model download. */
    data object RetryGuide : SettingsIntent

    /** Say that favorites stay before sending it. */
    data object ClearCache : SettingsIntent
    data class OpenLink(val link: SettingsLink) : SettingsIntent
}

sealed interface SettingsEffect {
    data class OpenUrl(val url: String) : SettingsEffect
    data object ShowLicenses : SettingsEffect
}

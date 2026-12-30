package com.ibrahimutkusarican.muse.presentation.detail

import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.UiText

data class DetailState(
    val artwork: ArtworkUi? = null,
    val content: Content = Content.Loading,
    val tab: DetailTab = DetailTab.Details,
    val guide: GuideState = GuideState.Hidden,
    val guideStyle: GuideStyle = GuideStyle.Standard,
    /** For "Based on the museum's record: title, date". */
    val guideSources: List<GuideSource> = emptyList(),
    /** Shows the "Demo" label. */
    val isDemoGuide: Boolean = false,
    /** "The Guide isn't available". Not shown before the device was asked. */
    val isGuideNoteVisible: Boolean = false,
    val isFavorite: Boolean = false,
)

enum class DetailTab { Guide, Details }

/** The fields of the museum's record that the Guide was given. */
enum class GuideSource { Title, Artist, Date, Medium, Style, Description }

sealed interface GuideState {
    /** No tabs, only the details. */
    data object Hidden : GuideState

    /** The model is downloading, or will be as soon as the Guide tab is opened. [progress] goes from 0 to 1. */
    data class Preparing(val progress: Float) : GuideState

    /** Ready, and nothing is written yet. */
    data object Idle : GuideState

    /** The whole answer so far. Empty until the first words arrive. */
    data class Streaming(val text: String) : GuideState

    /** Finished, or stopped by the user. */
    data class Done(val text: String) : GuideState
    data class Failed(val error: UiText) : GuideState
}

sealed interface DetailIntent {
    data class SelectTab(val tab: DetailTab) : DetailIntent
    data object ToggleFavorite : DetailIntent
    data class ChangeStyle(val style: GuideStyle) : DetailIntent
    data object StopGuide : DetailIntent

    /** Also starts the Guide when it was stopped before its first word. */
    data object RetryGuide : DetailIntent
    data object Retry : DetailIntent
    data object Share : DetailIntent
    data object OpenDescription : DetailIntent

    /** The back button on the screen. The system's Back does not come through here. */
    data object GoBack : DetailIntent
}

sealed interface DetailEffect {
    data class ShareArtwork(val title: String, val url: String) : DetailEffect
    data object ShowDescription : DetailEffect
}

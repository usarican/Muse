package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.detail.DetailState
import com.ibrahimutkusarican.muse.presentation.detail.GuideSource

// What Swift export of Kotlin 2.5.0 gets wrong. Try again without these after a Kotlin update.

/**
 * Swift export leaves out properties with the name `description`, without a warning. In Swift, `description` is then
 * the text of the whole object.
 */
fun museumDescription(artwork: ArtworkUi): String? = artwork.description

/** Reading a list of enums crashes in Swift, so it asks for them one by one. */
fun hasGuideSource(state: DetailState, source: GuideSource): Boolean = source in state.guideSources

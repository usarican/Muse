package com.ibrahimutkusarican.muse.core.design

/** One color in both themes, as 0xAARRGGBB. Each platform's theme turns it into its own color type. */
data class ColorToken(val light: Long, val dark: Long)

/** Roles that both platforms have. A platform that misses one does not compile. */
interface MuseColors {
    /** Screen ground. */
    val background: ColorToken

    /** Titles and body text. */
    val textPrimary: ColorToken

    /** Artist names, metadata, inactive tabs. */
    val textSecondary: ColorToken

    /** AI amber for text and icons: provenance, sparkle, streaming caret. */
    val aiText: ColorToken

    /** Fill of the Guide button. */
    val aiFill: ColorToken

    /** Label and icon on [aiFill]. */
    val onAi: ColorToken

    /** Ground of 'Understood as' chips and AI status rows. */
    val aiContainer: ColorToken

    /** Text and icons on [aiContainer]. */
    val onAiContainer: ColorToken
}

/** The AI color of both platforms. Nothing else may use it, and it never follows the artwork. */
private val AI_AMBER = ColorToken(light = 0xFF7A5200, dark = 0xFFF2C46D)

/** SwiftUI, for Liquid Glass. */
object IosColors : MuseColors {
    /** Gallery ground behind every screen: near-black wall in dark, plaster white in light. */
    override val background = ColorToken(light = 0xFFF7F7F5, dark = 0xFF0A0A0B)

    /** Primary text, glass button labels, focus ring, on [background], [fill] and glass. */
    override val textPrimary = ColorToken(light = 0xFF161618, dark = 0xFFF5F3EF)

    /** Artist names, metadata, inactive tab labels, on [background] and [fill]. */
    override val textSecondary = ColorToken(light = 0xFF5C5A55, dark = 0xFFA3A09A)

    /** AI amber for text and icons: caret, provenance, interpreted-chip text. For fills use [aiFill]. */
    override val aiText = AI_AMBER

    /** Fill of the Guide button and progress bars (.glassProminent tint). Same amber in both themes; label is [onAi]. */
    override val aiFill = ColorToken(light = 0xFFF2C46D, dark = 0xFFF2C46D)

    /** Label on an [aiFill] button, same in both themes. Never white on amber. */
    override val onAi = ColorToken(light = 0xFF1A1406, dark = 0xFF1A1406)

    /** Fill of the interpreted 'Understood as' chip and AI status rows. */
    override val aiContainer = ColorToken(light = 0x47F2C46D, dark = 0x1AF2C46D)
    override val onAiContainer = aiText

    /** Dates, source lines, footers, on [background] and [fill]. Not on glass over bright art. */
    val textTertiary = ColorToken(light = 0xFF686660, dark = 0xFF8E8B85)

    /** List separators and the Guide card frame. Decorative only. */
    val hairline = ColorToken(light = 0x1F000000, dark = 0x1FFFFFFF)

    /** Settings groups, idle chips, skeleton tiles, the search field when not over art. */
    val fill = ColorToken(light = 0x0D000000, dark = 0x14FFFFFF)

    /** The filled heart on [background] and [fill]. On artwork use [favoriteOnArt]. */
    val favorite = ColorToken(light = 0xFFC9264A, dark = 0xFFFF6B81)

    /** The filled heart on [glassOverArtBg], in both themes. */
    val favoriteOnArt = ColorToken(light = 0xFFFF6B81, dark = 0xFFFF6B81)

    /** Icons and text on artwork, its scrim or [glassOverArtBg], in both themes. */
    val onArt = ColorToken(light = 0xFFF5F3EF, dark = 0xFFF5F3EF)

    /** 1px edge of AI-tinted chips and the Guide card. Decorative: the amber text carries the meaning. */
    val aiTintBorder = ColorToken(light = 0x597A5200, dark = 0x59F2C46D)

    /** Ground of `museGlass` where the system's glass is not available: before iOS 26, or built with an older Xcode. */
    val glassBg = ColorToken(light = 0x99FFFFFF, dark = 0x80242428)

    /** 1px rim of glass controls. */
    val glassBorder = ColorToken(light = 0x1A000000, dark = 0x38FFFFFF)

    /**
     * Glass that floats directly on artwork. Stays dark in both themes; its icons use [onArt]. Dark enough for a
     * pale work: `GlassContrastTests` in the iOS app measures it.
     */
    val glassOverArtBg = ColorToken(light = 0xA3141418, dark = 0xA3141418)
}

/** Compose. Names follow the Material `ColorScheme` role where there is one. */
object AndroidColors : MuseColors {
    /** ColorScheme.background and surface: screen ground. */
    override val background = ColorToken(light = 0xFFF8F9FF, dark = 0xFF101418)

    /** onSurface: titles and body on background and every surfaceContainer. */
    override val textPrimary = ColorToken(light = 0xFF191C20, dark = 0xFFE1E2E8)

    /** onSurfaceVariant: metadata, inactive nav labels, supporting text. */
    override val textSecondary = ColorToken(light = 0xFF42474E, dark = 0xFFC2C7CF)

    /** tertiary = AI amber role: caret, provenance icon, AI text on [guideSurface]. Locked: never re-seeded. */
    override val aiText = AI_AMBER

    /** tertiaryContainer: interpreted 'Understood as' chips, AI ready rows, the Guide button. */
    override val aiFill = ColorToken(light = 0xFFFFDEA6, dark = 0xFF5C4300)

    /** onTertiaryContainer: text and icons on [aiContainer]. */
    override val onAi = ColorToken(light = 0xFF261900, dark = 0xFFFFDEA6)
    override val aiContainer = aiFill
    override val onAiContainer = onAi

    /** surfaceContainerLow: artwork tiles' placeholder, settings group cards. */
    val surfaceContainerLow = ColorToken(light = 0xFFF2F3FA, dark = 0xFF191C20)

    /** surfaceContainer: navigation bar, idle filter chips. */
    val surfaceContainer = ColorToken(light = 0xFFECEEF4, dark = 0xFF1D2024)

    /** surfaceContainerHigh: search bar container, list footers. */
    val surfaceContainerHigh = ColorToken(light = 0xFFE6E8EE, dark = 0xFF272A2F)

    /** outline: outlined chip and button borders. Not for body text. */
    val outline = ColorToken(light = 0xFF72777F, dark = 0xFF8C9199)

    /** outlineVariant: decorative dividers only. */
    val outlineVariant = ColorToken(light = 0xFFC2C7CF, dark = 0xFF42474E)

    /** primary (seed #2F628C): filled buttons, nav indicator icon, selected chips, focus ring. Re-seeded from artwork on Detail. */
    val primary = ColorToken(light = 0xFF2F628C, dark = 0xFF9ACBFA)

    /** onPrimary: labels on [primary]. */
    val onPrimary = ColorToken(light = 0xFFFFFFFF, dark = 0xFF003353)

    /** primaryContainer: tonal buttons, nav pill indicator, selected filter chips. */
    val primaryContainer = ColorToken(light = 0xFFCEE5FF, dark = 0xFF0D4A73)

    /** onPrimaryContainer: labels and icons on [primaryContainer]. */
    val onPrimaryContainer = ColorToken(light = 0xFF001D33, dark = 0xFFCEE5FF)

    /** onTertiary: label on an [aiText] fill. M3 default for tone 40, not in the screen spec. */
    val onTertiary = ColorToken(light = 0xFFFFFFFF, dark = 0xFF402D00)

    /** Custom role: Guide card ground. Text on it: [textPrimary], [textSecondary], [aiText]. */
    val guideSurface = ColorToken(light = 0xFFFFF4E2, dark = 0xFF2A2314)

    /** error: failed states' icon and Retry text. */
    val error = ColorToken(light = 0xFFBA1A1A, dark = 0xFFFFB4AB)

    /** errorContainer: error footer and failed-model rows, with [textPrimary] on it. */
    val errorContainer = ColorToken(light = 0xFFFFDAD6, dark = 0xFF93000A)
}

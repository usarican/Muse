package designtokens

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class DesignTokensTest {
    private val ios = """{ "name": "ios-ai", "light": "#7A5200", "dark": "#F2C46D", "use": "Amber." }"""
    private val md = """{ "name": "md-tertiary", "light": "#7A5200", "dark": "#F2C46D", "use": "Amber." }"""
    private val aiText = """{ "name": "ai-text", "ios": "ios-ai", "md": "md-tertiary", "use": "AI text." }"""

    private fun json(ios: String = this.ios, md: String = this.md, semantic: String = aiText) = """
        {
          "color": { "semantic": [$semantic], "ios": [$ios], "md": [$md] },
          "type": {
            "families": [{ "name": "serif", "value": "Instrument Serif" }],
            "scale": [{ "name": "type-44", "size": 44, "line": 48 }],
            "ios": [{ "name": "ios-title", "family": "serif", "size": "type-44", "weight": 400, "tracking": 1.4, "use": "Title." }]
          },
          "spacing": {
            "shared": [
              { "name": "space-16", "value": 16, "use": "Padding." },
              { "name": "space-20", "value": 20, "use": "Wide." }
            ],
            "semantic": [{ "name": "screen-margin", "ios": "space-20", "md": "space-16", "use": "Margin." }]
          },
          "radius": {},
          "size": {}
        }
    """

    private fun failure(json: String) = assertFailsWith<DesignTokenException> { DesignTokens.parse(json) }.message!!

    @Test
    fun `a light and dark pair reaches both platforms`() {
        val tokens = DesignTokens.parse(json())

        val kotlin = tokens.toKotlin()
        assertContains(kotlin.substringAfter("object Light").substringBefore("object Dark"), "const val AI_TEXT: Long = 0xFF7A5200")
        assertContains(kotlin.substringAfter("object Dark"), "const val AI_TEXT: Long = 0xFFF2C46D")
        val swift = tokens.toSwift()
        assertContains(swift.substringAfter("enum Light").substringBefore("enum Dark"), "static let aiText: UInt32 = 0xFF7A5200")
        assertContains(swift.substringAfter("enum Dark"), "static let aiText: UInt32 = 0xFFF2C46D")
    }

    @Test
    fun `a color with alpha becomes ARGB`() {
        val hairline = """{ "name": "ios-hairline", "light": "rgba(0,0,0,0.12)", "dark": "rgba(255,255,255,0.12)", "use": "Line." }"""
        val swift = DesignTokens.parse(json(ios = "$ios, $hairline")).toSwift()

        assertContains(swift, "static let hairline: UInt32 = 0x1F000000")
        assertContains(swift, "static let hairline: UInt32 = 0x1FFFFFFF")
    }

    @Test
    fun `alpha and channels out of range are not colors`() {
        assertEquals(null, argbOrNull("rgba(0,0,0,1.5)"))
        assertEquals(null, argbOrNull("rgba(256,0,0,1)"))
        assertEquals(null, argbOrNull("#7A52"))
    }

    @Test
    fun `a missing dark value fails and names the token`() {
        val noDark = """{ "name": "ios-ai", "light": "#7A5200", "use": "Amber." }"""

        assertEquals("Token \"ios-ai\" has no \"dark\" value", failure(json(ios = noDark)))
    }

    @Test
    fun `a semantic token missing on one platform fails`() {
        val iosOnly = """{ "name": "ai-text", "ios": "ios-ai", "use": "AI text." }"""

        assertEquals("Token \"ai-text\" has no \"md\" value", failure(json(semantic = iosOnly)))
    }

    @Test
    fun `a semantic token pointing at nothing fails`() {
        val wrong = """{ "name": "ai-text", "ios": "ios-ai", "md": "md-amber", "use": "AI text." }"""

        assertContains(failure(json(semantic = wrong)), "\"md-amber\"")
    }

    @Test
    fun `a misspelled key and a repeated name fail`() {
        assertContains(failure(json(ios = ios.replace("\"dark\"", "\"drak\""))), "unknown key: drak")
        assertContains(failure(json(ios = "$ios, $ios")), "\"ios-ai\" twice")
    }

    @Test
    fun `a platform name is hidden when a semantic name covers it`() {
        val tokens = DesignTokens.parse(json())

        assertFalse("TERTIARY" in tokens.toKotlin())
        assertFalse("static let ai:" in tokens.toSwift())
    }

    @Test
    fun `a semantic size takes each platform's own value`() {
        val tokens = DesignTokens.parse(json())

        assertContains(tokens.toKotlin(), "const val SCREEN_MARGIN = 16")
        assertContains(tokens.toSwift(), "static let screenMargin: Double = 20")
    }

    @Test
    fun `a type style gets its size from the shared scale`() {
        val swift = DesignTokens.parse(json()).toSwift()

        assertContains(swift, "static let family = \"Instrument Serif\"")
        assertContains(swift, "static let size: Double = 44")
        assertContains(swift, "static let lineHeight: Double = 48")
        assertContains(swift, "static let tracking: Double = 1.4")
    }
}

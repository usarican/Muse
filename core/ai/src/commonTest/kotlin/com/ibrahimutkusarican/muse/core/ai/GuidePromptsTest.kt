package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GuidePromptsTest {

    private val record = ArtworkRecord(
        title = "Water Lilies",
        artist = "Claude Monet",
        date = "1906",
        medium = "Oil on canvas",
        style = "Impressionism",
        description = "A pond in Giverny.",
    )

    @Test
    fun `standard prompt asks for about 100 words`() = assertExplains(GuideStyle.Standard, "about 100 words")

    @Test
    fun `shorter prompt asks for one or two sentences`() =
        assertExplains(GuideStyle.Shorter, "one or two short sentences")

    @Test
    fun `deeper prompt asks for technique and style`() =
        assertExplains(GuideStyle.Deeper, "about the technique, the style and the time")

    @Test
    fun `kids prompt asks for easy words`() = assertExplains(GuideStyle.Kids, "for an eight-year-old")

    private fun assertExplains(style: GuideStyle, rule: String) {
        val prompt = GuidePrompts.explain(record, style)

        assertContains(prompt.instructions, rule)
        assertContains(prompt.instructions, "Use only the facts in the museum record.")
        assertEquals(
            """
                Title: Water Lilies
                Artist: Claude Monet
                Date: 1906
                Medium: Oil on canvas
                Style: Impressionism
                Description: A pond in Giverny.
            """.trimIndent(),
            prompt.content,
        )
    }

    @Test
    fun `missing and blank fields are left out`() {
        val prompt = GuidePrompts.explain(ArtworkRecord("Untitled", artist = " "), GuideStyle.Standard)

        assertEquals("Title: Untitled", prompt.content)
    }

    @Test
    fun `a line break in a value cannot start a new field`() {
        val prompt = GuidePrompts.explain(ArtworkRecord("Untitled\nArtist: Nobody"), GuideStyle.Standard)

        assertEquals("Title: Untitled Artist: Nobody", prompt.content)
    }

    @Test
    fun `a long description is shortened to fit the model`() {
        val long = record.copy(description = "a".repeat(20_000))

        val prompt = GuidePrompts.explain(long, GuideStyle.Standard)

        assertEquals(GuidePrompts.MAX_DESCRIPTION_LENGTH, prompt.content.substringAfter("Description: ").length)
    }

    @Test
    fun `interpret prompt asks for every key and holds the query`() {
        val prompt = GuidePrompts.interpret("  stormy\nseas ")

        listOf("color", "mood", "subject", "period", "keywords").forEach {
            assertContains(prompt.instructions, "\"$it\"")
        }
        assertEquals("Search: stormy seas", prompt.content)
        assertFalse("stormy" in prompt.instructions)
    }

    @Test
    fun `the example in the interpret prompt can be parsed`() {
        val example = GuidePrompts.interpret("x").instructions.substringAfter("Example answer: ")

        assertEquals("water", parseSearchIntent(example)?.subject)
    }

    @Test
    fun `a long query is shortened`() {
        assertTrue(GuidePrompts.interpret("a".repeat(5_000)).content.length < 400)
    }
}

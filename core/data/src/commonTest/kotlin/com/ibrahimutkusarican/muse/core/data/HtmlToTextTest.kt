package com.ibrahimutkusarican.muse.core.data

import kotlin.test.Test
import kotlin.test.assertEquals

class HtmlToTextTest {

    @Test
    fun `paragraphs are separated by an empty line`() =
        assertText("One.\n\nTwo.", "<p>One.</p>\n<p>Two.</p>\n")

    @Test
    fun `br starts a new line`() {
        assertText("One\nTwo\nThree", "One<br>Two <br />\n Three")
        assertText("One\n\nTwo", "<p>One<br><br><br>Two</p>")
    }

    @Test
    fun `inline tags leave only their text`() =
        assertText(
            "See Nighthawks, by Hopper.",
            """See <em>Nighthawks</em>, by <a href="https://www.artic.edu/artists/1" target="_blank">Hopper</a>.""",
        )

    @Test
    fun `list items get their own line`() =
        assertText("Parts:\n\nleft\nright", "<p>Parts:</p><ol class=\"x\"><li>left</li><li>right</li></ol>")

    @Test
    fun `entities become characters`() {
        assertText("\"A\" & B’s café 🎨", "&quot;A&quot; &amp; B&rsquo;s caf&#233; &#x1F3A8;")
        assertText("a b", "a&nbsp;b")
    }

    @Test
    fun `an entity is decoded once`() = assertText("&lt;em>", "&amp;lt;em&gt;")

    @Test
    fun `what is not HTML stays`() {
        assertText("3 < 5 & 7 > 2", "3 < 5 & 7 > 2")
        assertText("&unknown; &#0;", "&unknown; &#0;")
    }

    private fun assertText(expected: String, html: String) = assertEquals(expected, html.htmlToText())
}

package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParseSearchIntentTest {

    @Test
    fun `valid JSON becomes an intent`() {
        val answer = """{"color":"blue","mood":"calm","subject":"water","period":null,"keywords":["painting"]}"""

        assertEquals(SearchIntent("blue", "calm", "water", null, listOf("painting")), parseSearchIntent(answer))
    }

    @Test
    fun `JSON inside a code block is found`() {
        assertEquals(SearchIntent(color = "red"), parseSearchIntent("Sure!\n```json\n{\"color\":\"red\"}\n```"))
    }

    @Test
    fun `missing and unknown keys and null keywords are fine`() {
        assertEquals(SearchIntent(mood = "sad"), parseSearchIntent("""{"mood":"sad","size":3,"keywords":null}"""))
    }

    @Test
    fun `broken JSON is null`() {
        listOf(
            "",
            "I cannot help with that.",
            "}{",
            """{"color":"blue","mood":""",
            """{"color":"blue" "mood"}""",
            """{"color":["blue"]}""",
        ).forEach { assertNull(parseSearchIntent(it), "for: $it") }
    }
}

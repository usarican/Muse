package com.ibrahimutkusarican.muse.ui.settings

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.map

class LicensesTest {

    @Test
    fun `every license has its text, and every text is shown`() {
        val texts = File("src/main/assets/licenses").list()!!.map { "licenses/$it" }

        assertEquals(texts.toSet(), licenses.map { it.file }.toSet())
    }
}

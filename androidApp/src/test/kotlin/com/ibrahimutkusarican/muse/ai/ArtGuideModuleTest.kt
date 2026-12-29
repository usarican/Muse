package com.ibrahimutkusarican.muse.ai

import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertSame

class ArtGuideModuleTest {

    @Test
    fun `Koin gives one checked guide`() {
        val koin = koinApplication { modules(artGuideModule) }.koin

        val guide = koin.get<ArtGuide>()

        assertIs<CheckedArtGuide>(guide)
        assertSame(guide, koin.get<ArtGuide>())
    }
}

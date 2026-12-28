package com.ibrahimutkusarican.muse

import org.koin.core.context.stopKoin
import org.koin.mp.KoinPlatform
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

class InitKoinTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun `initKoin starts Koin`() {
        initKoin()

        assertNotNull(KoinPlatform.getKoinOrNull())
    }
}

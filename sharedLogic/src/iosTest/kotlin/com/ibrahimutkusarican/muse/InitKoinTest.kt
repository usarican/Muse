package com.ibrahimutkusarican.muse

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import org.koin.core.context.stopKoin
import org.koin.mp.KoinPlatform

class InitKoinTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun `initKoin starts Koin`() {
        initKoin()

        assertNotNull(KoinPlatform.getKoinOrNull())
    }
}

package com.ibrahimutkusarican.muse

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import org.koin.core.context.stopKoin
import org.koin.mp.KoinPlatform

class InitKoinTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun `initKoin starts Koin`() {
        initKoin(NoImageCache)

        assertNotNull(KoinPlatform.getKoinOrNull())
    }
}

private object NoImageCache : ImageCache {
    override suspend fun size(keep: Set<String>) = 0L
    override suspend fun clear(keep: Set<String>) = Unit
    override suspend fun save(urls: Set<String>) = Unit
}

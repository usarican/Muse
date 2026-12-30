package com.ibrahimutkusarican.muse.image

import coil3.disk.DiskCache
import com.ibrahimutkusarican.muse.ui.resolve
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toOkioPath
import okio.Sink

class CoilImageCacheTest {

    private val folder = Files.createTempDirectory("images").toFile()

    /** Like a phone that is out of storage: nothing can be written next to the cache. */
    private var isFull = false
    private val files = object : ForwardingFileSystem(FileSystem.SYSTEM) {
        override fun sink(file: Path, mustCreate: Boolean): Sink {
            if (isFull && file.parent?.name != "cache") throw IOException("No space left on device")
            return super.sink(file, mustCreate)
        }
    }
    private val disk = DiskCache.Builder()
        .fileSystem(files)
        .directory(folder.resolve("cache").toOkioPath())
        .maxSizeBytes(1_000_000)
        .build()
    private val loaded = mutableListOf<String>()
    private val images = CoilImageCache({ disk }) { url ->
        loaded += url
        put(url)
    }

    @AfterTest
    fun tearDown() {
        disk.shutdown()
        folder.deleteRecursively()
    }

    private fun put(url: String) {
        val editor = disk.openEditor(url)!!
        disk.fileSystem.write(editor.metadata) { writeUtf8("meta") }
        disk.fileSystem.write(editor.data) { writeUtf8("image of $url") }
        editor.commit()
    }

    private fun read(url: String): String? =
        disk.openSnapshot(url)?.use { snapshot -> disk.fileSystem.read(snapshot.data) { readUtf8() } }

    @Test
    fun `clearing keeps the images it is told to`() = runTest {
        put("a")
        put("b")

        images.clear(keep = setOf("b", "never loaded"))

        assertNull(read("a"))
        assertEquals("image of b", read("b"))
        assertEquals(listOf("cache"), folder.list()!!.toList())
    }

    @Test
    fun `clearing needs no space for the images it keeps`() = runTest {
        put("a")
        put("b")
        isFull = true

        images.clear(keep = setOf("b"))

        assertNull(read("a"))
        assertEquals("image of b", read("b"))
    }

    @Test
    fun `the size is what clearing would free`() = runTest {
        put("a")
        put("b")
        val all = images.size(keep = emptySet())
        val withoutB = images.size(keep = setOf("b"))
        assertTrue(withoutB in 1..<all, "$withoutB of $all")

        images.clear(keep = setOf("b"))

        assertEquals(0, images.size(keep = setOf("b")))
    }

    @Test
    fun `only missing images are loaded`() = runTest {
        put("a")

        images.save(setOf("a", "b"))

        assertEquals(listOf("b"), loaded)
    }

    @Test
    fun `no cache is no error`() = runTest {
        val none = CoilImageCache({ null }) {}

        assertEquals(0, none.size(emptySet()))
        none.clear(emptySet())
        none.save(setOf("a"))
    }
}

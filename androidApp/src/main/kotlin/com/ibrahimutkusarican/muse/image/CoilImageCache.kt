package com.ibrahimutkusarican.muse.image

import coil3.disk.DiskCache
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.IOException

/**
 * Coil's disk cache as an [ImageCache]. Coil's keys are the URLs. It drops the images that were not used for the
 * longest time when it is full, so [save] also counts as using them.
 *
 * @param load gets one image from the museum into the cache.
 */
internal class CoilImageCache(
    private val diskCache: () -> DiskCache?,
    private val load: suspend (url: String) -> Unit,
) : ImageCache {

    /** [clear] takes the kept images out for a moment. Nothing may look for them then. */
    private val lock = Mutex()

    override suspend fun size(keep: Set<String>): Long = use(orElse = 0) { cache ->
        cache.size - keep.sumOf { url -> cache.read(url) { it.size(cache.fileSystem) } ?: 0 }
    }

    /**
     * Coil can only delete everything, so the images to keep are put aside and then put back. They are moved, not
     * copied, because a full phone has no space for copies.
     */
    override suspend fun clear(keep: Set<String>) = use(orElse = Unit) { cache ->
        val files = cache.fileSystem
        val aside = cache.directory.parent!! / "kept_images"
        try {
            files.deleteRecursively(aside)
            files.createDirectories(aside)
            val kept = keep.filterIndexed { index, url ->
                cache.read(url) {
                    files.atomicMove(it.metadata, aside / "$index.metadata")
                    files.atomicMove(it.data, aside / "$index.data")
                } != null
            }
            cache.clear()
            for (url in kept) {
                val index = keep.indexOf(url)
                cache.write(url) {
                    files.atomicMove(aside / "$index.metadata", it.metadata)
                    files.atomicMove(aside / "$index.data", it.data)
                }
            }
        } finally {
            files.deleteRecursively(aside)
        }
    }

    override suspend fun save(urls: Set<String>) {
        for (url in urls) {
            val isSaved = use(orElse = true) { cache -> cache.read(url) {} != null }
            if (!isSaved) load(url)
        }
    }

    /** Images are extra: without a cache, or when the phone is out of storage, there is just [orElse]. */
    private suspend fun <T> use(orElse: T, block: (DiskCache) -> T): T = withContext(Dispatchers.IO) {
        lock.withLock {
            try {
                diskCache()?.let(block) ?: orElse
            } catch (_: IOException) {
                orElse
            }
        }
    }
}

private fun <T> DiskCache.read(url: String, block: (DiskCache.Snapshot) -> T): T? = openSnapshot(url)?.use(block)

private fun DiskCache.write(url: String, block: (DiskCache.Editor) -> Unit) {
    val editor = openEditor(url) ?: return
    try {
        block(editor)
        editor.commit()
    } catch (e: IOException) {
        editor.abort()
        throw e
    }
}

private fun DiskCache.Snapshot.size(files: FileSystem): Long =
    (files.metadata(data).size ?: 0) + (files.metadata(metadata).size ?: 0)

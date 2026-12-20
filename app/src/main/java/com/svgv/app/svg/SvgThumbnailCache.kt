package com.svgv.app.svg

import android.content.ContentResolver
import android.graphics.Bitmap
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Memory-bounded LRU cache for asynchronously generated SVG thumbnails.
 */
object SvgThumbnailCache {
    private const val MAX_CACHE_KB = 8 * 1024 // 8 MB max cache
    private val failedUris = mutableSetOf<String>()
    private val failLock = Mutex()

    private val cache = object : LruCache<String, Bitmap>(MAX_CACHE_KB) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    fun get(key: String): Bitmap? = cache.get(key)

    suspend fun getOrRender(
        contentResolver: ContentResolver,
        uriString: String,
        sizePx: Int = 144
    ): Bitmap? {
        val cacheKey = "$uriString@$sizePx"
        cache.get(cacheKey)?.let { return it }

        val alreadyFailed = failLock.withLock { failedUris.contains(cacheKey) }
        if (alreadyFailed) return null

        return withContext(Dispatchers.IO) {
            val bitmap = try {
                SvgEngine.renderThumbnail(contentResolver, Uri.parse(uriString), sizePx)
            } catch (_: Throwable) {
                null
            }
            if (bitmap != null) {
                cache.put(cacheKey, bitmap)
            } else {
                failLock.withLock { failedUris.add(cacheKey) }
            }
            bitmap
        }
    }

    suspend fun invalidate(uriString: String) {
        failLock.withLock {
            failedUris.removeAll { it.startsWith("$uriString@") }
        }
        cache.snapshot().keys
            .filter { it.startsWith("$uriString@") }
            .forEach { cache.remove(it) }
    }

    fun clearAll() {
        cache.evictAll()
    }
}

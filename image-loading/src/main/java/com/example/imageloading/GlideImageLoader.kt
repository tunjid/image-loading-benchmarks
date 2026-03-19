package com.example.imageloading

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.bumptech.glide.Glide
import com.bumptech.glide.GlideBuilder
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory
import com.bumptech.glide.load.engine.cache.LruResourceCache
import java.io.File
import java.util.concurrent.CountDownLatch

class GlideImageLoader(
    context: Context,
    diskCacheSizeBytes: Long = 50L * 1024 * 1024,
    memoryCacheSizeBytes: Long = 10L * 1024 * 1024,
    diskCacheName: String = "glide_cache",
) : BenchmarkImageLoader {

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, diskCacheName)

    init {
        Glide.tearDown()
        Glide.init(
            appContext,
            GlideBuilder()
                .setMemoryCache(LruResourceCache(memoryCacheSizeBytes))
                .setDiskCache(
                    InternalCacheDiskCacheFactory(
                        appContext,
                        diskCacheName,
                        diskCacheSizeBytes,
                    )
                )
        )
    }

    override suspend fun loadBitmap(url: String, width: Int, height: Int): Bitmap {
        return Glide.with(appContext)
            .asBitmap()
            .load(url)
            .override(width, height)
            .submit()
            .get()
    }

    override suspend fun loadBitmap(bytes: ByteArray, width: Int, height: Int): Bitmap {
        return Glide.with(appContext)
            .asBitmap()
            .load(bytes)
            .override(width, height)
            .submit()
            .get()
    }

    override suspend fun loadBitmap(uri: Uri, width: Int, height: Int): Bitmap {
        return Glide.with(appContext)
            .asBitmap()
            .load(uri)
            .override(width, height)
            .submit()
            .get()
    }

    override fun clearMemoryCache() {
        val latch = CountDownLatch(1)
        Handler(Looper.getMainLooper()).post {
            Glide.get(appContext).clearMemory()
            latch.countDown()
        }
        latch.await()
    }

    override fun clearDiskCache() {
        Glide.get(appContext).clearDiskCache()
    }

    override fun cleanup() {
        Glide.tearDown()
        cacheDir.deleteRecursively()
    }
}

package com.example.imageloading

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Size
import coil3.toBitmap
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import java.io.File
import java.nio.ByteBuffer

class CoilImageLoader(
    private val context: Context,
    diskCacheSizeBytes: Long = 50L * 1024 * 1024,
    memoryCacheSizeBytes: Long = 10L * 1024 * 1024,
    okHttpClient: OkHttpClient = OkHttpClient(),
    diskCacheName: String = "coil_cache",
) : BenchmarkImageLoader {

    private val cacheDir = File(context.cacheDir, diskCacheName)

    private val imageLoader = ImageLoader.Builder(context)
        .memoryCache {
            MemoryCache.Builder()
                .maxSizeBytes(memoryCacheSizeBytes)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(File(context.cacheDir, diskCacheName).toOkioPath())
                .maxSizeBytes(diskCacheSizeBytes)
                .build()
        }
        .components {
            add(OkHttpNetworkFetcherFactory(callFactory = okHttpClient))
        }
        .build()

    override suspend fun loadBitmap(url: String, width: Int, height: Int): Bitmap {
        return executeRequest(data = url, width = width, height = height)
    }

    override suspend fun loadBitmap(bytes: ByteArray, width: Int, height: Int): Bitmap {
        return executeRequest(data = ByteBuffer.wrap(bytes), width = width, height = height)
    }

    override suspend fun loadBitmap(uri: Uri, width: Int, height: Int): Bitmap {
        return executeRequest(data = uri, width = width, height = height)
    }

    private suspend fun executeRequest(data: Any, width: Int, height: Int): Bitmap {
        val request = ImageRequest.Builder(context)
            .data(data)
            .size(Size(width, height))
            .build()
        val result = imageLoader.execute(request)
        return (result as SuccessResult).image.toBitmap()
    }

    override fun clearMemoryCache() {
        imageLoader.memoryCache?.clear()
    }

    override fun clearDiskCache() {
        imageLoader.diskCache?.clear()
    }

    override fun cleanup() {
        imageLoader.shutdown()
        cacheDir.deleteRecursively()
    }
}

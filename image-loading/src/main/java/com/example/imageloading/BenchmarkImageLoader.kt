package com.example.imageloading

import android.graphics.Bitmap
import android.net.Uri

interface BenchmarkImageLoader {
    suspend fun loadBitmap(url: String, width: Int, height: Int): Bitmap
    suspend fun loadBitmap(bytes: ByteArray, width: Int, height: Int): Bitmap
    suspend fun loadBitmap(uri: Uri, width: Int, height: Int): Bitmap
    fun clearMemoryCache()
    fun clearDiskCache()
    fun cleanup()
}

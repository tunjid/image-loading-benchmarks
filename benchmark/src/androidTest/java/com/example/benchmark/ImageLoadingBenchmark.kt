package com.example.benchmark

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.imageloading.BenchmarkImageLoader
import com.example.imageloading.CoilImageLoader
import com.example.imageloading.GlideImageLoader
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
class ImageLoadingBenchmark {

    @get:Rule
    val benchmarkRule = BenchmarkRule()

    private lateinit var mockWebServer: MockWebServer
    private lateinit var imageUrl: String
    private lateinit var batchUrls: List<String>
    private lateinit var imageBytes: ByteArray
    private val assetUri = Uri.parse("file:///android_asset/test_image.png")
    private val cacheCounter = AtomicInteger(0)

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun newCoilLoader(diskCacheName: String = "coil_cache"): BenchmarkImageLoader =
        CoilImageLoader(
            context = context,
            diskCacheSizeBytes = 10L * 1024 * 1024,
            memoryCacheSizeBytes = 5L * 1024 * 1024,
            diskCacheName = diskCacheName,
        )

    private fun newGlideLoader(diskCacheName: String = "glide_cache"): BenchmarkImageLoader =
        GlideImageLoader(
            context = context,
            diskCacheSizeBytes = 10L * 1024 * 1024,
            memoryCacheSizeBytes = 5L * 1024 * 1024,
            diskCacheName = diskCacheName,
        )

    private fun uniqueCacheName(prefix: String): String =
        "${prefix}_${cacheCounter.getAndIncrement()}"

    @Before
    fun setup() {
        imageBytes = createSolidColorPng(100, 100, Color.RED)

        mockWebServer = MockWebServer()
        mockWebServer.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                return MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "image/png")
                    .setBodyDelay(200, TimeUnit.MILLISECONDS)
                    .setBody(Buffer().write(imageBytes))
            }
        }
        mockWebServer.start()
        imageUrl = mockWebServer.url("/image.png").toString()
        batchUrls = (1..5).map { mockWebServer.url("/image_$it.png").toString() }
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    // -- Coil: Network benchmarks --

    @Test
    fun coil_network_warmCache() {
        val loader = newCoilLoader()
        runBlocking { loader.loadBitmap(imageUrl, 100, 100) }

        benchmarkRule.measureRepeated {
            runBlocking { loader.loadBitmap(imageUrl, 100, 100) }
        }
        loader.cleanup()
    }

    @Test
    fun coil_network_coldCache() {
        var loader: BenchmarkImageLoader? = null

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader?.cleanup()
                loader = newCoilLoader(uniqueCacheName("coil"))
            }
            runBlocking { loader!!.loadBitmap(imageUrl, 100, 100) }
        }
        loader?.cleanup()
    }

    // -- Coil: Byte array benchmarks --

    @Test
    fun coil_byteArray() {
        val loader = newCoilLoader()

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader.clearMemoryCache()
            }
            runBlocking { loader.loadBitmap(imageBytes, 100, 100) }
        }
        loader.cleanup()
    }

    // -- Coil: Asset benchmarks --

    @Test
    fun coil_asset_warmCache() {
        val loader = newCoilLoader()
        runBlocking { loader.loadBitmap(assetUri, 100, 100) }

        benchmarkRule.measureRepeated {
            runBlocking { loader.loadBitmap(assetUri, 100, 100) }
        }
        loader.cleanup()
    }

    @Test
    fun coil_asset_coldCache() {
        var loader: BenchmarkImageLoader? = null

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader?.cleanup()
                loader = newCoilLoader(uniqueCacheName("coil"))
            }
            runBlocking { loader!!.loadBitmap(assetUri, 100, 100) }
        }
        loader?.cleanup()
    }

    // -- Glide: Network benchmarks --

    @Test
    fun glide_network_warmCache() {
        val loader = newGlideLoader()
        runBlocking { loader.loadBitmap(imageUrl, 100, 100) }

        benchmarkRule.measureRepeated {
            runBlocking { loader.loadBitmap(imageUrl, 100, 100) }
        }
        loader.cleanup()
    }

    @Test
    fun glide_network_coldCache() {
        var loader: BenchmarkImageLoader? = null

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader?.cleanup()
                loader = newGlideLoader(uniqueCacheName("glide"))
            }
            runBlocking { loader!!.loadBitmap(imageUrl, 100, 100) }
        }
        loader?.cleanup()
    }

    // -- Glide: Byte array benchmarks --

    @Test
    fun glide_byteArray() {
        val loader = newGlideLoader()

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader.clearMemoryCache()
            }
            runBlocking { loader.loadBitmap(imageBytes, 100, 100) }
        }
        loader.cleanup()
    }

    // -- Glide: Asset benchmarks --

    @Test
    fun glide_asset_warmCache() {
        val loader = newGlideLoader()
        runBlocking { loader.loadBitmap(assetUri, 100, 100) }

        benchmarkRule.measureRepeated {
            runBlocking { loader.loadBitmap(assetUri, 100, 100) }
        }
        loader.cleanup()
    }

    @Test
    fun glide_asset_coldCache() {
        var loader: BenchmarkImageLoader? = null

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader?.cleanup()
                loader = newGlideLoader(uniqueCacheName("glide"))
            }
            runBlocking { loader!!.loadBitmap(assetUri, 100, 100) }
        }
        loader?.cleanup()
    }

    // -- Coil: Batch network benchmarks --

    @Test
    fun coil_network_5sequential() {
        var loader: BenchmarkImageLoader? = null

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader?.cleanup()
                loader = newCoilLoader(uniqueCacheName("coil"))
            }
            runBlocking {
                for (url in batchUrls) {
                    loader!!.loadBitmap(url, 100, 100)
                }
            }
        }
        loader?.cleanup()
    }

    // -- Glide: Batch network benchmarks --

    @Test
    fun glide_network_5sequential() {
        var loader: BenchmarkImageLoader? = null

        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                loader?.cleanup()
                loader = newGlideLoader(uniqueCacheName("glide"))
            }
            runBlocking {
                for (url in batchUrls) {
                    loader!!.loadBitmap(url, 100, 100)
                }
            }
        }
        loader?.cleanup()
    }

    private fun createSolidColorPng(width: Int, height: Int, color: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(color)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        bitmap.recycle()
        return outputStream.toByteArray()
    }
}

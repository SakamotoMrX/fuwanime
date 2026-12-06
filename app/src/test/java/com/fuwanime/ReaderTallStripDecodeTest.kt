package com.fuwanime

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.SuccessResult
import coil3.size.Dimension
import coil3.size.Size
import coil3.request.ImageRequest
import coil3.size.Precision
import com.fuwanime.ui.manga.readerImageRequest
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ReaderTallStripDecodeTest {
    @Test fun tallStripKeepsDisplayWidth() = runBlocking {
        val png = ByteArrayOutputStream().also { ImageIO.write(BufferedImage(1080, 12000, BufferedImage.TYPE_INT_RGB), "png", it) }.toByteArray()
        val server = MockWebServer().apply { enqueue(MockResponse().setBody(Buffer().write(png))); start() }
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val loader = ImageLoader.Builder(ctx).components { add(OkHttpNetworkFetcherFactory()) }.build()
        val base = readerImageRequest(ctx, server.url("/p.png").toString())
        val res = loader.execute(base.newBuilder().size(Size(1080, Dimension.Undefined)).build())
        server.shutdown()
        if (res is coil3.request.ErrorResult) throw AssertionError("TALLSTRIP error " + res.throwable.toString(), res.throwable)
        val img = (res as SuccessResult).image
        println("TALLSTRIP decoded ${img.width}x${img.height} from 1080x12000")
        assertTrue("decoded ${img.width}x${img.height}", img.width >= 1080)
    }
}

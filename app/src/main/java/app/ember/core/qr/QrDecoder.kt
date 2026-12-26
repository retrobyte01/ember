package app.ember.core.qr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import java.nio.ByteBuffer

/**
 * Pure open-source ZXing QR decoder for CameraX frames and gallery images.
 */
object QrDecoder {
    private val decodeHints: Map<DecodeHintType, Any> = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.CHARACTER_SET to "UTF-8",
        DecodeHintType.TRY_HARDER to true
    )

    fun decodeImageProxy(proxy: ImageProxy): String? {
        val plane = proxy.planes.firstOrNull() ?: return null
        val yBytes = extractTightYPlane(
            buffer = plane.buffer,
            width = proxy.width,
            height = proxy.height,
            rowStride = plane.rowStride,
            pixelStride = plane.pixelStride
        )
        return decodeYuv(yBytes, proxy.width, proxy.height)
    }

    fun decodeBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 1400): String? {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var sampleSize = 1
        while (rawW / sampleSize > maxDimension || rawH / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        return try {
            decodeBitmap(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    fun decodeBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return null
        val safeBitmap = if (bitmap.config == Bitmap.Config.ARGB_8888) {
            bitmap
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        }
        return try {
            val pixels = IntArray(width * height)
            safeBitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            decodeRgb(pixels, width, height)
        } finally {
            if (safeBitmap !== bitmap) {
                safeBitmap.recycle()
            }
        }
    }

    fun decodeRgb(pixels: IntArray, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || pixels.size < width * height) return null
        return decodeSource(RGBLuminanceSource(width, height, pixels))
    }

    fun decodeYuv(yPlane: ByteArray, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || yPlane.size < width * height) return null
        val source = PlanarYUVLuminanceSource(yPlane, width, height, 0, 0, width, height, false)
        return decodeSource(source)
    }

    private fun decodeSource(source: LuminanceSource): String? {
        val reader = QRCodeReader()
        val candidates = arrayOf(
            BinaryBitmap(HybridBinarizer(source)),
            BinaryBitmap(HybridBinarizer(source.invert())),
            BinaryBitmap(GlobalHistogramBinarizer(source))
        )
        for (candidate in candidates) {
            val text = try {
                reader.decode(candidate, decodeHints).text
            } catch (_: Exception) {
                null
            } finally {
                reader.reset()
            }
            if (!text.isNullOrBlank()) return text
        }
        return null
    }

    private fun extractTightYPlane(
        buffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int
    ): ByteArray {
        val dup = buffer.duplicate().apply { rewind() }
        val output = ByteArray(width * height)
        if (pixelStride == 1 && rowStride == width && dup.remaining() >= output.size) {
            dup.get(output)
            return output
        }

        val rowBuffer = ByteArray(rowStride)
        for (row in 0 until height) {
            val rowStart = row * rowStride
            if (rowStart >= dup.limit()) break
            dup.position(rowStart)
            val available = minOf(rowStride, dup.remaining())
            dup.get(rowBuffer, 0, available)
            val outOffset = row * width
            if (pixelStride == 1) {
                val copyLen = minOf(width, available)
                System.arraycopy(rowBuffer, 0, output, outOffset, copyLen)
            } else {
                for (col in 0 until width) {
                    val srcIdx = col * pixelStride
                    if (srcIdx >= available) break
                    output[outOffset + col] = rowBuffer[srcIdx]
                }
            }
        }
        return output
    }
}

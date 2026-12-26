package app.ember

import app.ember.core.qr.QrDecoder
import app.ember.core.qr.QrPayload
import app.ember.domain.model.IouDirection
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Test

class IouQrPayloadTest {
    @Test
    fun receiverDirectionAlwaysFlipsSenderPerspective() {
        val theyOweSender = QrPayload.NewIouRequest(
            ref = "nv-123",
            senderDirection = IouDirection.THEY_OWE_ME,
            amountPaise = 1500_00L,
            reason = "Tickets",
            createdEpochDay = 200,
            dueEpochDay = 210,
            senderName = "Rahul",
            note = ""
        )
        assertEquals(IouDirection.I_OWE_THEM, theyOweSender.receiverDirection)

        val senderOwesThem = theyOweSender.copy(senderDirection = IouDirection.I_OWE_THEM)
        assertEquals(IouDirection.THEY_OWE_ME, senderOwesThem.receiverDirection)
    }

    @Test
    fun zxingDecoderDecodesRgbAndInvertedAndYuvQrPayloads() {
        val payload = "ember://iou?ref=nv-999&dir=1&amt=250000"
        val size = 256
        val matrix = QRCodeWriter().encode(
            payload,
            BarcodeFormat.QR_CODE,
            size,
            size,
            mapOf(EncodeHintType.MARGIN to 2)
        )
        val rgb = IntArray(size * size)
        val invertedRgb = IntArray(size * size)
        val yuv = ByteArray(size * size)

        for (y in 0 until size) {
            val rowOffset = y * size
            for (x in 0 until size) {
                val black = matrix.get(x, y)
                rgb[rowOffset + x] = if (black) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
                invertedRgb[rowOffset + x] = if (black) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
                yuv[rowOffset + x] = if (black) 0x10.toByte() else 0xEB.toByte()
            }
        }

        assertEquals(payload, QrDecoder.decodeRgb(rgb, size, size))
        assertEquals(payload, QrDecoder.decodeRgb(invertedRgb, size, size))
        assertEquals(payload, QrDecoder.decodeYuv(yuv, size, size))
    }
}

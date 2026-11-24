package com.lantonium.veripago.ui.components

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QrBitmapCropTest {
    @Test
    fun cropRemovesWalletCardMarginsAndKeepsTheSameQrPayload() {
        val payload = "veripago-test-payload-qr-54"
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 160, 160)
        val source = Bitmap.createBitmap(420, 500, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.WHITE)
            for (y in 0 until matrix.height) {
                for (x in 0 until matrix.width) {
                    if (matrix[x, y]) setPixel(130 + x, 170 + y, android.graphics.Color.BLACK)
                }
            }
        }

        val cropped = source.cropToQrForDisplay()
        val decoded = decodeQr(cropped)

        assertTrue("the crop should remove the card's wide margins", cropped.width < 240)
        assertTrue("the crop should remove the card's tall margins", cropped.height < 240)
        assertEquals(payload, decoded)
    }

    private fun decodeQr(bitmap: Bitmap): String {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
        return MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source))).text
    }
}

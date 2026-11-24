package com.lantonium.veripago.ui.components

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** Crop a QR image for display only; the stored/uploaded source remains unchanged. */
internal fun Bitmap.cropToQrForDisplay(): Bitmap {
    val detected = runCatching {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        val source = RGBLuminanceSource(width, height, pixels)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val hints = mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.TRY_HARDER to true,
        )
        MultiFormatReader().decode(bitmap, hints).resultPoints
            .takeIf { it.size >= 3 }
            ?.let { points ->
                val left = points.minOf { it.x }
                val top = points.minOf { it.y }
                val right = points.maxOf { it.x }
                val bottom = points.maxOf { it.y }
                val padding = max(right - left, bottom - top) * 0.30f
                val cropLeft = floor(left - padding).toInt().coerceIn(0, width - 1)
                val cropTop = floor(top - padding).toInt().coerceIn(0, height - 1)
                val cropRight = ceil(right + padding).toInt().coerceIn(cropLeft + 1, width)
                val cropBottom = ceil(bottom + padding).toInt().coerceIn(cropTop + 1, height)
                Bitmap.createBitmap(this, cropLeft, cropTop, cropRight - cropLeft, cropBottom - cropTop)
            }
    }.getOrNull()

    // Merchant wallet QR cards place the code at the center. This fallback still
    // enlarges those cards if a low-resolution photo cannot be decoded by ZXing.
    if (detected != null) return detected
    val side = (min(width, height) * 0.70f).toInt().coerceAtLeast(1)
    val left = ((width - side) / 2).coerceAtLeast(0)
    val top = ((height - side) / 2).coerceAtLeast(0)
    val safeWidth = min(side, width - left).coerceAtLeast(1)
    val safeHeight = min(side, height - top).coerceAtLeast(1)
    return Bitmap.createBitmap(this, left, top, safeWidth, safeHeight)
}

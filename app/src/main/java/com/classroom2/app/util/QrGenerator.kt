package com.classroom2.app.util

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/**
 * Generates QR code bitmaps from string data.
 * Used by the professor to create session attendance codes.
 */
object QrGenerator {

    /**
     * Generate a QR code bitmap from the given content string.
     * @param content The data to encode in the QR code
     * @param size Width and height in pixels
     * @return A Bitmap containing the QR code
     */
    fun generate(content: String, size: Int = 512): Bitmap {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )

        val bitMatrix = QRCodeWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            size,
            size,
            hints
        )

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(
                    x, y,
                    if (bitMatrix[x, y]) android.graphics.Color.BLACK
                    else android.graphics.Color.WHITE
                )
            }
        }
        return bitmap
    }

    /**
     * Generate a session code string with embedded metadata.
     * Format: "C2|{courseName}|{timestamp}|{randomId}"
     */
    fun generateSessionCode(courseName: String): String {
        val timestamp = System.currentTimeMillis()
        val randomId = (1000..9999).random()
        return "C2|$courseName|$timestamp|$randomId"
    }

    /**
     * Parse a session code and extract the course name.
     * @return Course name or null if invalid format.
     */
    fun parseSessionCode(code: String): String? {
        val parts = code.split("|")
        return if (parts.size >= 3 && parts[0] == "C2") parts[1] else null
    }
}

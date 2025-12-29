package com.example.trueauthprototype.data

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

object QRGenerator {
    /**
     * Converts a string (OTP|Company) into a Bitmap image (QR Code)
     */
    fun generateQRCode(content: String): Bitmap {
        val size = 512 // Pixels
        val writer = QRCodeWriter()

        // Create a bit matrix (the black and white pattern)
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)

        // Create a Bitmap to hold the pixels
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

        for (x in 0 until size) {
            for (y in 0 until size) {
                // If the matrix bit is 1, draw black; otherwise, draw white
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }
}
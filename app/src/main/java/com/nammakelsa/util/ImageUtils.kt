package com.nammakelsa.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream

object ImageUtils {
    fun compressImage(uri: Uri, context: Context): ByteArray {
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        val outputStream = ByteArrayOutputStream()
        
        // Compress to 80% quality and check size, target < 500KB
        var quality = 80
        originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        
        while (outputStream.toByteArray().size > 500 * 1024 && quality > 10) {
            outputStream.reset()
            quality -= 10
            originalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        }
        
        return outputStream.toByteArray()
    }
}

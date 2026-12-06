package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object MediaCodecHelper {
    private const val MAX_DIM_PX = 640
    private const val MAX_BASE64_LEN = 380_000

    suspend fun encodeImageToCompactBase64(context: Context, uri: Uri): String =
        withContext(Dispatchers.IO) {
            val resolver = context.applicationContext.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIM_PX)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext ""

            compressBitmapToBase64(decoded)
        }

    suspend fun extractVideoPosterBase64(context: Context, uri: Uri): String =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context.applicationContext, uri)
                val frame = retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
                    ?: return@withContext ""
                compressBitmapToBase64(frame)
            } catch (_: Exception) {
                ""
            } finally {
                runCatching { retriever.release() }
            }
        }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

    private fun compressBitmapToBase64(source: Bitmap): String {
        val scaled = scaleDownIfNeeded(source, MAX_DIM_PX)
        var quality = 78
        var encoded = ""
        while (quality >= 40) {
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val candidate = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            encoded = candidate
            if (candidate.length <= MAX_BASE64_LEN) break
            quality -= 12
        }
        if (scaled !== source) {
            scaled.recycle()
        }
        source.recycle()
        return if (encoded.length <= MAX_BASE64_LEN) encoded else ""
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim || largest <= 0) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private fun computeInSampleSize(width: Int, height: Int, reqMax: Int): Int {
        var inSample = 1
        var w = width
        var h = height
        while (w > reqMax * 2 || h > reqMax * 2) {
            w /= 2
            h /= 2
            inSample *= 2
        }
        return inSample.coerceAtLeast(1)
    }
}

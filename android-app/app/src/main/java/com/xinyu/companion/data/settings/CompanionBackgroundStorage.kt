package com.xinyu.companion.data.settings

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

interface CompanionBackgroundStorage {
    fun importBackground(companionId: String, sourceUri: Uri): Result<String>

    fun clearBackground(companionId: String)
}

class LocalCompanionBackgroundStorage(
    private val context: Context,
) : CompanionBackgroundStorage {
    private val backgroundDir: File
        get() = File(context.filesDir, DIR_NAME).apply { mkdirs() }

    override fun importBackground(
        companionId: String,
        sourceUri: Uri,
    ): Result<String> = runCatching {
        val decoded = decodeSampledBitmap(sourceUri)
            ?: throw IllegalArgumentException("无法读取所选背景图")
        val prefix = "background_${safeId(companionId)}_"
        val target = File(backgroundDir, "${prefix}${System.currentTimeMillis()}.jpg")
        try {
            FileOutputStream(target).use { stream ->
                if (!decoded.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)) {
                    throw IllegalStateException("无法保存背景图")
                }
            }
        } finally {
            decoded.recycle()
        }
        backgroundDir.listFiles()
            ?.filter {
                it.name.startsWith(prefix) && it.absolutePath != target.absolutePath
            }
            ?.forEach { runCatching { it.delete() } }
        target.absolutePath
    }

    override fun clearBackground(companionId: String) {
        val prefix = "background_${safeId(companionId)}_"
        backgroundDir.listFiles()
            ?.filter { it.name.startsWith(prefix) }
            ?.forEach { runCatching { it.delete() } }
    }

    private fun decodeSampledBitmap(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        var halfWidth = bounds.outWidth / 2
        var halfHeight = bounds.outHeight / 2
        while (halfWidth / sample >= MAX_DIMENSION_PX &&
            halfHeight / sample >= MAX_DIMENSION_PX
        ) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val sampled = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: return null
        val maxSide = maxOf(sampled.width, sampled.height)
        if (maxSide <= MAX_DIMENSION_PX) return sampled
        val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
        val scaled = Bitmap.createScaledBitmap(
            sampled,
            (sampled.width * scale).toInt().coerceAtLeast(1),
            (sampled.height * scale).toInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== sampled) sampled.recycle()
        return scaled
    }

    private fun safeId(value: String): String = value
        .replace(Regex("[^A-Za-z0-9_-]"), "_")
        .take(80)

    private companion object {
        const val DIR_NAME = "backgrounds"
        const val MAX_DIMENSION_PX = 1_920
        const val JPEG_QUALITY = 88
    }
}

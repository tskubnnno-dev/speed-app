package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

private const val TAG = "MediaProcessor"
private const val MAX_IMAGE_DIM = 1280
private const val MAX_VIDEO_INLINE_BYTES = 15 * 1024 * 1024 // Stay well under 20MB inline limit

data class ProcessedImageAttachment(
    val bitmap: Bitmap,
    val label: String,
    val sourceUri: String? = null
)

data class ProcessedVideoAttachment(
    val uriString: String,
    val thumbnail: Bitmap?,
    val videoBytes: ByteArray?,
    val mimeType: String,
    val durationSeconds: Int,
    val fileSizeBytes: Long
)

object MediaProcessor {

    suspend fun processImageUri(context: Context, uri: Uri): Result<ProcessedImageAttachment> =
        withContext(Dispatchers.IO) {
            try {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext Result.failure(IllegalStateException("Зураг унших боломжгүй байна."))
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                    ?: return@withContext Result.failure(IllegalStateException("Зургийн формат дэмжигдэхгүй байна."))
                val resized = scaleDown(decoded, MAX_IMAGE_DIM)
                Result.success(
                    ProcessedImageAttachment(
                        bitmap = resized,
                        label = "Зураг (${resized.width}x${resized.height})",
                        sourceUri = uri.toString()
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process image URI", e)
                Result.failure(Exception("Зураг боловсруулахад алдаа гарлаа."))
            }
        }

    fun processCameraBitmap(bitmap: Bitmap): ProcessedImageAttachment {
        val resized = scaleDown(bitmap, MAX_IMAGE_DIM)
        return ProcessedImageAttachment(
            bitmap = resized,
            label = "Камерын зураг"
        )
    }

    suspend fun processVideoUri(context: Context, uri: Uri): Result<ProcessedVideoAttachment> =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                val durationSec = (durationMs / 1000L).toInt().coerceAtLeast(1)
                val frame = retriever.getFrameAtTime(durationMs.coerceAtMost(1_000_000L))
                    ?.let { scaleDown(it, 960) }

                val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(16 * 1024)
                    var total = 0
                    var read: Int
                    while (input.read(buf).also { read = it } != -1) {
                        total += read
                        if (total > MAX_VIDEO_INLINE_BYTES) {
                            return@use null // Too large for inline; fall back to extracted keyframe + metadata
                        }
                        out.write(buf, 0, read)
                    }
                    out.toByteArray()
                }
                val mime = context.contentResolver.getType(uri) ?: "video/mp4"
                val sizeBytes = rawBytes?.size?.toLong() ?: (MAX_VIDEO_INLINE_BYTES + 1L)
                Result.success(
                    ProcessedVideoAttachment(
                        uriString = uri.toString(),
                        thumbnail = frame,
                        videoBytes = rawBytes,
                        mimeType = mime,
                        durationSeconds = durationSec,
                        fileSizeBytes = sizeBytes
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to process video URI", e)
                Result.failure(Exception("Видео боловсруулахад алдаа гарлаа. Богино видео эсвэл зураг сонгоно уу."))
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }
}

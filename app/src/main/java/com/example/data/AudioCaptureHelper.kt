package com.example.data

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

private const val TAG = "AudioCaptureHelper"
private const val MAX_INLINE_AUDIO_BYTES = 16 * 1024 * 1024 // Keep well below 20MB inline limit

data class RecordedAudioClip(
    val bytes: ByteArray,
    val mimeType: String = "audio/mp4",
    val durationSeconds: Int
)

class AudioCaptureHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMillis: Long = 0L

    fun startRecording(): Result<Unit> {
        return try {
            stopAndDiscard()
            val file = File(context.cacheDir, "speed_voice_${System.currentTimeMillis()}.m4a")
            outputFile = file
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64_000)
                setAudioSamplingRate(16_000)
                setMaxDuration(60_000) // Max 60s emergency voice note
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            startTimeMillis = System.currentTimeMillis()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio recording", e)
            stopAndDiscard()
            Result.failure(Exception("Микрофон асаахад алдаа гарлаа: ${e.localizedMessage ?: "Дахин оролдоно уу."}"))
        }
    }

    fun stopAndRead(): Result<RecordedAudioClip> {
        val mr = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (mr == null || file == null) {
            return Result.failure(IllegalStateException("Аудио бичлэг эхлээгүй байна."))
        }
        return try {
            try {
                mr.stop()
            } catch (e: RuntimeException) {
                Log.w(TAG, "Recorder stop runtime exception (too short clip?)", e)
            } finally {
                mr.release()
            }
            val durationSec = ((System.currentTimeMillis() - startTimeMillis) / 1000L).toInt().coerceAtLeast(1)
            if (!file.exists() || file.length() == 0L) {
                file.delete()
                return Result.failure(IllegalStateException("Дуу бичигдээгүй байна. Арай удаан дарж ярина уу."))
            }
            if (file.length() > MAX_INLINE_AUDIO_BYTES) {
                file.delete()
                return Result.failure(IllegalStateException("Аудио бичлэгийн хэмжээ хэт том байна (дээд хэмжээ 16MB)."))
            }
            val bytes = file.readBytes()
            // Remove temporary audio file immediately for privacy
            file.delete()
            Result.success(
                RecordedAudioClip(
                    bytes = bytes,
                    mimeType = "audio/mp4",
                    durationSeconds = durationSec
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read recorded audio", e)
            file.delete()
            Result.failure(e)
        }
    }

    fun stopAndDiscard() {
        val mr = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (mr != null) {
            try {
                mr.stop()
            } catch (_: Exception) {
            }
            try {
                mr.release()
            } catch (_: Exception) {
            }
        }
        file?.delete()
    }
}

package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SpeedAiAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiAssistantResponse(
    val transcript: String,
    val summary: String,
    val observedFacts: List<String>,
    val hypotheses: List<String>,
    val warningSigns: List<String>,
    val safeSteps: List<String>,
    val dontSteps: List<String>,
    val followUpQuestions: List<String>,
    val recommendedGuideIds: List<String>,
    val recommendedCategory: EmergencyCategory,
    val shouldHighlightSos: Boolean,
    val isCriticalRedFlag: Boolean,
    val whenToCallPro: String,
    val disclaimer: String
)

class SpeedAiAssistantService {

    private val assistantSchema = Schema.obj(
        properties = mapOf(
            "transcript" to Schema.string(
                description = "If audio was supplied, Mongolian transcription of what the caller said; otherwise empty string"
            ),
            "summary" to Schema.string(
                description = "Concise, calm Mongolian summary of the situation"
            ),
            "observedFacts" to Schema.array(
                items = Schema.string(),
                description = "Strictly what is visibly/audibly observable in the text, photo, or video (no diagnosis)"
            ),
            "hypotheses" to Schema.array(
                items = Schema.string(),
                description = "Possible concerns or uncertainties clearly labeled as hypotheses, NOT confirmed diagnoses"
            ),
            "warningSigns" to Schema.array(
                items = Schema.string(),
                description = "Red flag or danger signs to watch carefully"
            ),
            "safeSteps" to Schema.array(
                items = Schema.string(),
                description = "Short step-by-step safe actions in Mongolian"
            ),
            "dontSteps" to Schema.array(
                items = Schema.string(),
                description = "Actions the user MUST NOT do"
            ),
            "followUpQuestions" to Schema.array(
                items = Schema.string(),
                description = "0 to 3 brief clarifying questions; MUST be empty if isCriticalRedFlag is true"
            ),
            "recommendedGuideIds" to Schema.array(
                items = Schema.string(),
                description = "IDs from [BLEEDING, BURN, BREATHING, SCENE_SAFETY] matching the situation"
            ),
            "recommendedCategory" to Schema.enumeration(
                values = listOf("MEDICAL", "POLICE", "FIRE", "RESCUE", "DISASTER", "OTHER"),
                description = "Most appropriate SPEED emergency category"
            ),
            "shouldHighlightSos" to Schema.boolean(
                description = "True when emergency SOS button should be visually emphasized"
            ),
            "isCriticalRedFlag" to Schema.boolean(
                description = "True for breathing difficulty, unconsciousness, severe bleeding, chest pain, stroke signs, active fire, or life-threatening danger"
            ),
            "whenToCallPro" to Schema.string(
                description = "Clear Mongolian explanation of when to contact 101/102/103/105 or SPEED SOS"
            ),
            "disclaimer" to Schema.string(
                description = "Clear Mongolian disclaimer that AI does not diagnose, prescribe doses, or replace doctors"
            )
        )
    )

    private val systemInstruction = content {
        text(
            """
            Та бол Монгол Улсын SPEED нэгдсэн шуурхай тусламжийн 'SPEED AI ТУСЛАХ' олон төрлийн (текст, дуу хоолой, зураг, видео) ухаалаг туслах.
            Хатуу дүрэм:
            1. Бүх хариуг товч, ойлгомжтой, алхамчилсан монгол хэлээр өгнө.
            2. Хэрэв аудио ирсэн бол эхлээд хэрэглэгчийн яриаг монгол текст болгон хөрвүүлж transcript талбарт бичнэ.
            3. Зураг, видео анализ хийхдээ харагдаж буй бодит мэдээллийг (observedFacts) болон таамаглалыг (hypotheses) хатуу ялгана. Хугарал, дотор гэмтэл, өвчний оношийг хэзээ ч баталгаатай тогтоосон мэт бичиж болохгүй.
            4. Эмнэлгийн онош тавихгүй, эмийн тун дур мэдэн заахгүй, мэргэжлийн эмчийн тусламжийг орлохгүй.
            5. Амьсгалын хүндрэл, ухаан алдалт, их хэмжээний цус алдалт, хүчтэй цээжний өвдөлт, харвалтын шинж, гал түймрийн идэвхтэй аюул илэрвэл isCriticalRedFlag=true, shouldHighlightSos=true болгож, followUpQuestions-ийг хоосон орхиж, нэн даруй 101/102/103/105 болон SPEED SOS дуудахыг заана.
            6. Тохирох зурагт анхны тусламжийн заавар байвал recommendedGuideIds талбарт дараах ID-гаас сонгож оруулна: BLEEDING, BURN, BREATHING, SCENE_SAFETY.
            """.trimIndent()
        )
    }

    private fun modelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = assistantSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = modelConfig(ThinkingLevel.LOW),
            systemInstruction = systemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = modelConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun sendMultimodalMessage(
        userText: String,
        historySummary: String,
        locationAddress: String,
        audioClip: RecordedAudioClip? = null,
        imageAttachment: ProcessedImageAttachment? = null,
        videoAttachment: ProcessedVideoAttachment? = null
    ): Result<AiAssistantResponse> {
        val promptContent = content("user") {
            if (historySummary.isNotBlank()) {
                text("Өмнөх ярианы товч контекст:\n$historySummary")
            }
            text("Хэрэглэгчийн одоогийн байршил: $locationAddress")
            if (audioClip != null) {
                text("Дараах аудио бичлэгийг (${audioClip.durationSeconds} сек) сонсоод эхлээд монгол текст болгон transcript талбарт хөрвүүлж, нөхцөл байдлыг үнэлнэ үү.")
                inlineData(audioClip.bytes, audioClip.mimeType)
            }
            if (imageAttachment != null) {
                text("Хэрэглэгч дараах зургийг илгээлээ. Зөвхөн харагдаж буй мэдээлэл ба болзошгүй таамаглалыг ялгаж үнэлнэ үү.")
                image(imageAttachment.bitmap)
            }
            if (videoAttachment != null) {
                if (videoAttachment.videoBytes != null) {
                    text("Хэрэглэгч дараах видеог (${videoAttachment.durationSeconds} сек) илгээлээ. Видеоноос харагдах орчин, аюул болон анхны тусламжийн алхмыг үнэлнэ үү.")
                    inlineData(videoAttachment.videoBytes, videoAttachment.mimeType)
                } else if (videoAttachment.thumbnail != null) {
                    text("Хэрэглэгч ${videoAttachment.durationSeconds} секундын видео илгээсэн (хэмжээ том тул гол хүрээ зургийг хавсаргалаа).")
                    image(videoAttachment.thumbnail)
                } else {
                    text("Хэрэглэгч ${videoAttachment.durationSeconds} секундын видео илгээсэн боловч видео хүрээг задлахад хангалтгүй байна. Тайлбар болон асуулгаар тусална уу.")
                }
            }
            val cleaned = userText.trim()
            if (cleaned.isNotBlank()) {
                text("Хэрэглэгчийн мессеж: $cleaned")
            } else {
                text("Илгээсэн дуу хоолой / зураг / видео мэдээлэлд үндэслэн монгол хэлээр шуурхай үнэлгээ, аюулгүй алхмуудыг өгнө үү.")
            }
        }

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptContent).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI хоосон хариу буцаалаа. Дахин оролдоно уу."))
            }
            val json = JSONObject(jsonString)
            Result.success(
                AiAssistantResponse(
                    transcript = json.optString("transcript"),
                    summary = json.optString("summary"),
                    observedFacts = json.optStringList("observedFacts"),
                    hypotheses = json.optStringList("hypotheses"),
                    warningSigns = json.optStringList("warningSigns"),
                    safeSteps = json.optStringList("safeSteps"),
                    dontSteps = json.optStringList("dontSteps"),
                    followUpQuestions = json.optStringList("followUpQuestions"),
                    recommendedGuideIds = json.optStringList("recommendedGuideIds"),
                    recommendedCategory = EmergencyCategory.fromString(json.optString("recommendedCategory")),
                    shouldHighlightSos = json.optBoolean("shouldHighlightSos", false),
                    isCriticalRedFlag = json.optBoolean("isCriticalRedFlag", false),
                    whenToCallPro = json.optString("whenToCallPro"),
                    disclaimer = json.optString(
                        "disclaimer",
                        "AI нь эмнэлгийн онош тавихгүй, эмийн тун заахгүй, мэргэжлийн эмчийн тусламжийг орлохгүй."
                    )
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI assistant timed out", e)
            Result.failure(Exception("AI хариу өгөх хугацаа дууслаа. Дахин оролдоно уу."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI assistant failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI туслахтай холбогдоход алдаа гарлаа."))
        }
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotBlank()) add(item)
            }
        }
    }
}

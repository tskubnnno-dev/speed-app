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

private const val TAG = "SpeedAiService"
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

class SpeedAiService {

    private val triageSchema = Schema.obj(
        properties = mapOf(
            "suggestedCategory" to Schema.enumeration(
                values = listOf("MEDICAL", "POLICE", "FIRE", "RESCUE", "DISASTER", "OTHER"),
                description = "Recommended emergency category"
            ),
            "suggestedPriority" to Schema.enumeration(
                values = listOf("CRITICAL", "HIGH", "MEDIUM", "LOW"),
                description = "Recommended urgency level"
            ),
            "summary" to Schema.string(
                description = "Concise Mongolian summary of the emergency call for dispatcher"
            ),
            "missingInfo" to Schema.array(
                items = Schema.string(),
                description = "Short Mongolian list of missing details dispatcher should ask caller"
            ),
            "operatorAdvice" to Schema.string(
                description = "Actionable Mongolian guidance for the authorized dispatcher"
            ),
            "citizenFirstAidTip" to Schema.string(
                description = "Calm immediate safety guidance in Mongolian for the caller"
            ),
            "disclaimer" to Schema.string(
                description = "Short Mongolian note that AI only assists and staff make the final decision"
            )
        )
    )

    private val systemPrompt = content {
        text(
            "Та Монгол Улсын SPEED нэгдсэн шуурхай тусламж, SOS дуудлагын ухаалаг платформд туслах хиймэл оюун ухаан. " +
                "Бүх хариуг товч, тодорхой, мэргэжлийн монгол хэлээр өгнө үү. " +
                "AI нь хүний амь насанд нөлөөлөх шийдвэрийг дангаар гаргахгүй; эцсийн баталгаажуулалт, багийн томилолтыг " +
                "зөвхөн эрх бүхий ажилтан хийнэ гэдгийг заавал дурдана."
        )
    }

    private fun triageConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = triageSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = triageConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = triageConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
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

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeEmergency(
        selectedCategory: EmergencyCategory,
        description: String,
        address: String,
        accuracyMeters: Double
    ): Result<AiTriageResult> {
        val cleanDesc = description.trim().ifBlank { "Дэлгэрэнгүй тайлбар одоогоор оруулаагүй байна." }
        val prompt = """
            Дараах SOS дуудлагын мэдээллийг шинжилж, JSON хэлбэрээр зөвлөмж өгнө үү:
            - Хэрэглэгчийн сонгосон төрөл: ${selectedCategory.titleMn} (${selectedCategory.name})
            - Хаяг / байршил: $address
            - GPS нарийвчлал: ${accuracyMeters.toInt()} метр
            - Иргэний тайлбар: $cleanDesc
        """.trimIndent()

        return try {
            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI хоосон хариу буцаалаа. Дахин оролдоно уу."))
            }
            val json = JSONObject(jsonString)
            val missingArray = json.optJSONArray("missingInfo")
            val missingList = buildList {
                if (missingArray != null) {
                    for (i in 0 until missingArray.length()) {
                        val item = missingArray.optString(i)
                        if (item.isNotBlank()) add(item)
                    }
                }
            }
            Result.success(
                AiTriageResult(
                    suggestedCategory = EmergencyCategory.fromString(json.optString("suggestedCategory")),
                    suggestedPriority = CallPriority.fromString(json.optString("suggestedPriority")),
                    summary = json.optString("summary"),
                    missingInfo = missingList,
                    operatorAdvice = json.optString("operatorAdvice"),
                    citizenFirstAidTip = json.optString("citizenFirstAidTip"),
                    disclaimer = json.optString(
                        "disclaimer",
                        "AI нь зөвхөн туслах зөвлөмж өгнө. Эцсийн шийдвэр болон багийн томилолтыг эрх бүхий ажилтан хариуцна."
                    )
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI triage timed out", e)
            Result.failure(Exception("AI шинжилгээний хугацаа дууслаа. Дахин оролдоно уу.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI triage failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI шинжилгээ амжилтгүй боллоо.", e))
        }
    }
}

package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiAssistantResponse
import com.example.data.AudioCaptureHelper
import com.example.data.EmergencyCategory
import com.example.data.MediaProcessor
import com.example.data.ProcessedImageAttachment
import com.example.data.ProcessedVideoAttachment
import com.example.data.RecordedAudioClip
import com.example.data.SpeedAiAssistantService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PrivacyRetention(val labelMn: String) {
    SESSION_ONLY("Зөвхөн энэ сессэд"),
    ONE_DAY("24 цагийн дараа устгах"),
    MANUAL_DELETE("Хэрэглэгч гараар устгах")
}

data class AiChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String = "",
    val timestampMillis: Long = System.currentTimeMillis(),
    val audioDurationSeconds: Int? = null,
    val imageThumbnail: Bitmap? = null,
    val imageUri: String? = null,
    val videoThumbnail: Bitmap? = null,
    val videoDurationSeconds: Int? = null,
    val aiResponse: AiAssistantResponse? = null,
    val errorMessage: String? = null
)

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val isRecording: Boolean = false,
    val recordingSeconds: Int = 0,
    val pendingAudio: RecordedAudioClip? = null,
    val pendingImage: ProcessedImageAttachment? = null,
    val pendingVideo: ProcessedVideoAttachment? = null,
    val hasAudioConsent: Boolean = false,
    val hasMediaConsent: Boolean = false,
    val retentionPolicy: PrivacyRetention = PrivacyRetention.SESSION_ONLY,
    val statusError: String? = null
)

class SpeedAiAssistantViewModel(
    private val aiAssistantService: SpeedAiAssistantService = SpeedAiAssistantService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AiAssistantUiState(
            messages = listOf(
                AiChatMessage(
                    id = "welcome_msg",
                    isFromUser = false,
                    text = "Сайн байна уу! Би SPEED AI ТУСЛАХ. Та текст бичих, дуу хоолой бичих, зураг болон видео илгээж нөхцөл байдлаа хуваалцаарай. Би аюулгүй анхны тусламжийн алхамчилсан зурагт заавар болон шаардлагатай үед SOS дуудлага өгөхөд тусална."
                )
            )
        )
    )
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private var audioHelper: AudioCaptureHelper? = null
    private var recordingTimerJob: Job? = null

    fun grantAudioConsent() {
        _uiState.update { it.copy(hasAudioConsent = true) }
    }

    fun grantMediaConsent() {
        _uiState.update { it.copy(hasMediaConsent = true) }
    }

    fun setRetentionPolicy(policy: PrivacyRetention) {
        _uiState.update { it.copy(retentionPolicy = policy) }
    }

    fun clearStatusError() {
        _uiState.update { it.copy(statusError = null) }
    }

    fun startVoiceRecording(context: Context) {
        val helper = AudioCaptureHelper(context.applicationContext)
        audioHelper = helper
        val res = helper.startRecording()
        res.fold(
            onSuccess = {
                _uiState.update { it.copy(isRecording = true, recordingSeconds = 0, statusError = null) }
                recordingTimerJob?.cancel()
                recordingTimerJob = viewModelScope.launch {
                    while (true) {
                        delay(1000L)
                        _uiState.update { st ->
                            if (!st.isRecording) st
                            else st.copy(recordingSeconds = st.recordingSeconds + 1)
                        }
                    }
                }
            },
            onFailure = { err ->
                _uiState.update { it.copy(isRecording = false, statusError = err.message) }
            }
        )
    }

    fun stopVoiceRecording() {
        recordingTimerJob?.cancel()
        val helper = audioHelper
        audioHelper = null
        if (helper == null) return
        val res = helper.stopAndRead()
        res.fold(
            onSuccess = { clip ->
                _uiState.update {
                    it.copy(isRecording = false, recordingSeconds = 0, pendingAudio = clip, statusError = null)
                }
            },
            onFailure = { err ->
                _uiState.update {
                    it.copy(isRecording = false, recordingSeconds = 0, statusError = err.message)
                }
            }
        )
    }

    fun cancelVoiceRecording() {
        recordingTimerJob?.cancel()
        audioHelper?.stopAndDiscard()
        audioHelper = null
        _uiState.update { it.copy(isRecording = false, recordingSeconds = 0) }
    }

    fun attachImageUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val res = MediaProcessor.processImageUri(context, uri)
            res.fold(
                onSuccess = { img -> _uiState.update { it.copy(pendingImage = img, statusError = null) } },
                onFailure = { err -> _uiState.update { it.copy(statusError = err.message) } }
            )
        }
    }

    fun attachCameraBitmap(bitmap: Bitmap) {
        val processed = MediaProcessor.processCameraBitmap(bitmap)
        _uiState.update { it.copy(pendingImage = processed, statusError = null) }
    }

    fun attachVideoUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val res = MediaProcessor.processVideoUri(context, uri)
            res.fold(
                onSuccess = { vid -> _uiState.update { it.copy(pendingVideo = vid, statusError = null) } },
                onFailure = { err -> _uiState.update { it.copy(statusError = err.message) } }
            )
        }
    }

    fun clearPendingAudio() {
        _uiState.update { it.copy(pendingAudio = null) }
    }

    fun clearPendingImage() {
        _uiState.update { it.copy(pendingImage = null) }
    }

    fun clearPendingVideo() {
        _uiState.update { it.copy(pendingVideo = null) }
    }

    fun sendMessage(text: String, locationAddress: String) {
        val snapshot = _uiState.value
        val cleanText = text.trim()
        if (cleanText.isBlank() &&
            snapshot.pendingAudio == null &&
            snapshot.pendingImage == null &&
            snapshot.pendingVideo == null
        ) {
            return
        }

        val audio = snapshot.pendingAudio
        val image = snapshot.pendingImage
        val video = snapshot.pendingVideo

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isFromUser = true,
            text = cleanText,
            audioDurationSeconds = audio?.durationSeconds,
            imageThumbnail = image?.bitmap,
            imageUri = image?.sourceUri,
            videoThumbnail = video?.thumbnail,
            videoDurationSeconds = video?.durationSeconds
        )

        val historySummary = snapshot.messages
            .takeLast(6)
            .joinToString("\n") { m ->
                if (m.isFromUser) "Хэрэглэгч: ${m.text.ifBlank { "[медиа илгээсэн]" }}"
                else "AI: ${m.aiResponse?.summary ?: m.text}"
            }

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isSending = true,
                pendingAudio = null,
                pendingImage = null,
                pendingVideo = null,
                statusError = null
            )
        }

        viewModelScope.launch {
            val res = aiAssistantService.sendMultimodalMessage(
                userText = cleanText,
                historySummary = historySummary,
                locationAddress = locationAddress,
                audioClip = audio,
                imageAttachment = image,
                videoAttachment = video
            )
            res.fold(
                onSuccess = { aiResp ->
                    val aiMsg = AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        isFromUser = false,
                        text = aiResp.summary,
                        aiResponse = aiResp
                    )
                    _uiState.update { st ->
                        st.copy(messages = st.messages + aiMsg, isSending = false)
                    }
                },
                onFailure = { err ->
                    val errorMsg = AiChatMessage(
                        id = "err_${System.currentTimeMillis()}",
                        isFromUser = false,
                        errorMessage = err.message ?: "AI шинжилгээ амжилтгүй боллоо."
                    )
                    _uiState.update { st ->
                        st.copy(messages = st.messages + errorMsg, isSending = false)
                    }
                }
            )
        }
    }

    fun deleteMessage(messageId: String) {
        _uiState.update { st ->
            st.copy(messages = st.messages.filterNot { it.id == messageId })
        }
    }

    fun clearAllHistoryAndRevokeCache() {
        cancelVoiceRecording()
        _uiState.update {
            AiAssistantUiState(
                messages = listOf(
                    AiChatMessage(
                        id = "welcome_reset_${System.currentTimeMillis()}",
                        isFromUser = false,
                        text = "Өмнөх яриа болон түр хадгалсан аудио/медиа өгөгдөл устгагдлаа. Шинээр асууж эхлээрэй."
                    )
                ),
                hasAudioConsent = it.hasAudioConsent,
                hasMediaConsent = it.hasMediaConsent,
                retentionPolicy = it.retentionPolicy
            )
        }
    }

    fun buildLatestHandoffSummary(): Pair<EmergencyCategory, String> {
        val latestAi = _uiState.value.messages.lastOrNull { it.aiResponse != null }?.aiResponse
        val latestUser = _uiState.value.messages.lastOrNull { it.isFromUser }
        val category = latestAi?.recommendedCategory ?: EmergencyCategory.MEDICAL
        val summaryParts = buildList {
            if (!latestAi?.transcript.isNullOrBlank()) {
                add("Ярианы бичлэгээс: \"${latestAi!!.transcript}\"")
            } else if (!latestUser?.text.isNullOrBlank()) {
                add("Иргэний тайлбар: ${latestUser!!.text}")
            }
            if (!latestAi?.summary.isNullOrBlank()) {
                add("AI товч дүгнэлт: ${latestAi!!.summary}")
            }
            if (!latestAi?.observedFacts.isNullOrEmpty()) {
                add("Ажиглагдсан зүйл: ${latestAi!!.observedFacts.joinToString("; ")}")
            }
        }
        return category to summaryParts.joinToString("\n").ifBlank { "${category.titleMn} — SPEED AI туслахаас шилжүүлэв." }
    }

    override fun onCleared() {
        super.onCleared()
        recordingTimerJob?.cancel()
        audioHelper?.stopAndDiscard()
    }
}

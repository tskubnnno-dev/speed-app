package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AiAssistantResponse
import com.example.data.EmergencyCategory
import com.example.data.FirstAidLibrary
import com.example.data.LocationState
import com.example.ui.components.FirstAidVisualCard
import com.example.ui.components.formatClock
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedBrandOrange
import com.example.ui.theme.SpeedBrandOrangeContainer
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedMedicalBlueContainer
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSuccessGreenContainer
import com.example.ui.theme.SpeedSurfaceGray
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AiAssistantUiState
import com.example.viewmodel.AiChatMessage
import com.example.viewmodel.PrivacyRetention

private enum class PendingConsentAction {
    AUDIO, CAMERA, PHOTO, VIDEO
}

@Composable
fun AiAssistantScreen(
    uiState: AiAssistantUiState,
    location: LocationState,
    onGrantAudioConsent: () -> Unit,
    onGrantMediaConsent: () -> Unit,
    onSetRetentionPolicy: (PrivacyRetention) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onAttachImageUri: (android.net.Uri) -> Unit,
    onAttachCameraBitmap: (android.graphics.Bitmap) -> Unit,
    onAttachVideoUri: (android.net.Uri) -> Unit,
    onClearPendingAudio: () -> Unit,
    onClearPendingImage: () -> Unit,
    onClearPendingVideo: () -> Unit,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onClearAllHistory: () -> Unit,
    onClearError: () -> Unit,
    onTriggerSosHandoff: (EmergencyCategory, String) -> Unit,
    buildHandoffSummary: () -> Pair<EmergencyCategory, String>
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var pendingConsentAction by remember { mutableStateOf<PendingConsentAction?>(null) }
    var sosHandoffCategory by remember { mutableStateOf<EmergencyCategory?>(null) }
    val listState = rememberLazyListState()

    val latestAiResp = remember(uiState.messages) {
        uiState.messages.lastOrNull { it.aiResponse != null }?.aiResponse
    }
    val highlightSos = latestAiResp?.shouldHighlightSos == true || latestAiResp?.isCriticalRedFlag == true

    LaunchedEffect(uiState.messages.size, uiState.isSending) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    // Launchers
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachImageUri(uri) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onAttachVideoUri(uri) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp -> if (bmp != null) onAttachCameraBitmap(bmp) }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartRecording()
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
    }

    fun executeAction(action: PendingConsentAction) {
        when (action) {
            PendingConsentAction.AUDIO -> {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (granted) onStartRecording() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
            PendingConsentAction.CAMERA -> {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                if (granted) cameraLauncher.launch(null) else cameraPermLauncher.launch(Manifest.permission.CAMERA)
            }
            PendingConsentAction.PHOTO -> {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            PendingConsentAction.VIDEO -> {
                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
            }
        }
    }

    fun requestWithConsent(action: PendingConsentAction) {
        val allowed = if (action == PendingConsentAction.AUDIO) uiState.hasAudioConsent else uiState.hasMediaConsent
        if (allowed) executeAction(action) else pendingConsentAction = action
    }

    val quickPrompts = listOf(
        "Би мотоциклоос унаад хөлөө хөдөлгөж чадахгүй байна, маш их өвдөж байна",
        "Гараа халуун усанд түлчихлээ, яах вэ?",
        "Гүн зүсэгдээд цус зогсохгүй байна",
        "Ойр байгаа хүн гэнэт ухаан алдаад уналаа"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpeedSurfaceGray)
    ) {
        // AI Assistant Sub-header
        Surface(color = SpeedWhite, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SpeedMedicalBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = SpeedMedicalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SPEED AI ТУСЛАХ",
                            style = MaterialTheme.typography.titleMedium,
                            color = SpeedNavy,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Дуу хоолой · Зураг · Видео · Текст (Gemini)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                IconButton(
                    onClick = { showPrivacyDialog = true },
                    modifier = Modifier.testTag("ai_privacy_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PrivacyTip,
                        contentDescription = "Нууцлал ба өгөгдлийн тохиргоо",
                        tint = SpeedNavy
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Medical & Simulation transparency note
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SpeedBrandOrangeContainer,
                    border = BorderStroke(1.dp, SpeedBrandOrange.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Санамж: AI нь эмнэлгийн онош тавихгүй, эмийн тун заахгүй, эмчийг орлохгүй. Амь насанд аюултай үед 101, 102, 103, 105 руу шууд залгана уу.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SpeedNavy,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Sample prompts when only welcome message is shown
            if (uiState.messages.size <= 1) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Жишээ асуултууд:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        quickPrompts.forEach { sample ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSendMessage(sample) },
                                shape = RoundedCornerShape(12.dp),
                                color = SpeedWhite,
                                border = BorderStroke(1.dp, SpeedBorder)
                            ) {
                                Text(
                                    text = "“$sample”",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpeedNavy,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(uiState.messages, key = { it.id }) { msg ->
                if (msg.isFromUser) {
                    UserChatBubble(
                        message = msg,
                        onDelete = { onDeleteMessage(msg.id) }
                    )
                } else {
                    AiChatBubble(
                        message = msg,
                        onQuickReply = { reply -> onSendMessage(reply) },
                        onRequestSos = { cat -> sosHandoffCategory = cat }
                    )
                }
            }

            if (uiState.isSending) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = SpeedMedicalBlue,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Gemini мэдээллийг шинжилж байна...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Quick SOS Integration Strip (Section 7)
        Surface(
            color = if (highlightSos) SpeedSosRedContainer else SpeedWhite,
            border = BorderStroke(
                width = 1.dp,
                color = if (highlightSos) SpeedSosRed.copy(alpha = 0.4f) else SpeedDivider
            )
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Button(
                        onClick = {
                            val (cat, _) = buildHandoffSummary()
                            sosHandoffCategory = cat
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SpeedSosRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("ai_sos_handoff_button")
                    ) {
                        Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("SOS тусламж хүсэх", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                val quickCats = listOf(
                    EmergencyCategory.MEDICAL to "Эмнэлэг",
                    EmergencyCategory.POLICE to "Цагдаа",
                    EmergencyCategory.FIRE to "Гал түймэр",
                    EmergencyCategory.RESCUE to "Аврах"
                )
                items(quickCats) { (cat, label) ->
                    FilterChip(
                        selected = latestAiResp?.recommendedCategory == cat && highlightSos,
                        onClick = { sosHandoffCategory = cat },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = {
                            Icon(cat.icon, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.color,
                            selectedLabelColor = SpeedWhite,
                            selectedLeadingIconColor = SpeedWhite
                        )
                    )
                }
            }
        }

        // Error banner if capture/processing failed
        AnimatedVisibility(visible = uiState.statusError != null) {
            Surface(
                color = SpeedSosRedContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.statusError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = SpeedSosRed,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onClearError) {
                        Icon(Icons.Filled.Close, contentDescription = "Хаах", tint = SpeedSosRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Bottom Multimodal Composer
        Surface(
            color = SpeedWhite,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pending Attachments Preview Row
                if (uiState.pendingAudio != null || uiState.pendingImage != null || uiState.pendingVideo != null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.pendingAudio?.let { clip ->
                            item {
                                AttachmentChip(
                                    label = "Аудио (${clip.durationSeconds} сек)",
                                    icon = Icons.Filled.GraphicEq,
                                    accent = SpeedMedicalBlue,
                                    onRemove = onClearPendingAudio
                                )
                            }
                        }
                        uiState.pendingImage?.let { img ->
                            item {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SpeedSurfaceGray)
                                        .border(1.dp, SpeedBorder, RoundedCornerShape(10.dp))
                                        .padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        bitmap = img.bitmap.asImageBitmap(),
                                        contentDescription = "Хавсаргасан зураг",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(img.label, style = MaterialTheme.typography.labelSmall, color = SpeedNavy)
                                    IconButton(onClick = onClearPendingImage) {
                                        Icon(Icons.Filled.Close, contentDescription = "Авах", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        uiState.pendingVideo?.let { vid ->
                            item {
                                AttachmentChip(
                                    label = "Видео (${vid.durationSeconds} сек)",
                                    icon = Icons.Filled.Videocam,
                                    accent = SpeedBrandOrange,
                                    onRemove = onClearPendingVideo
                                )
                            }
                        }
                    }
                }

                // Active Microphone Recording Bar
                if (uiState.isRecording) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SpeedSosRedContainer,
                        border = BorderStroke(1.dp, SpeedSosRed.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(SpeedSosRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Дуу бичиж байна... ${uiState.recordingSeconds} сек",
                                style = MaterialTheme.typography.labelLarge,
                                color = SpeedSosRed,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onCancelRecording) {
                                Text("Цуцлах", color = TextSecondary)
                            }
                            Button(
                                onClick = onStopRecording,
                                colors = ButtonDefaults.buttonColors(containerColor = SpeedSosRed),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Зогсоох")
                            }
                        }
                    }
                } else {
                    // Text input + Send button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Нөхцөл байдлаа бичнэ үү...") },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input")
                        )
                        Surface(
                            shape = CircleShape,
                            color = SpeedNavy
                        ) {
                            IconButton(
                                onClick = {
                                    onSendMessage(inputText)
                                    inputText = ""
                                },
                                enabled = !uiState.isSending,
                                modifier = Modifier.testTag("ai_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Илгээх",
                                    tint = SpeedWhite
                                )
                            }
                        }
                    }

                    // Bottom Multimodal Toolbar: Mic, Camera, Photo, Video
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MediaActionButton(
                            icon = Icons.Filled.Mic,
                            label = "Микрофон",
                            accent = SpeedSosRed,
                            tag = "ai_mic_button",
                            onClick = { requestWithConsent(PendingConsentAction.AUDIO) }
                        )
                        MediaActionButton(
                            icon = Icons.Filled.CameraAlt,
                            label = "Камер",
                            accent = SpeedNavy,
                            tag = "ai_camera_button",
                            onClick = { requestWithConsent(PendingConsentAction.CAMERA) }
                        )
                        MediaActionButton(
                            icon = Icons.Filled.Image,
                            label = "Зураг",
                            accent = SpeedMedicalBlue,
                            tag = "ai_photo_button",
                            onClick = { requestWithConsent(PendingConsentAction.PHOTO) }
                        )
                        MediaActionButton(
                            icon = Icons.Filled.Videocam,
                            label = "Видео",
                            accent = SpeedBrandOrange,
                            tag = "ai_video_button",
                            onClick = { requestWithConsent(PendingConsentAction.VIDEO) }
                        )
                    }
                }
            }
        }
    }

    // Explicit Consent Dialog before Audio / Camera / Photo / Video processing (Section 8)
    if (pendingConsentAction != null) {
        val action = pendingConsentAction!!
        val isAudio = action == PendingConsentAction.AUDIO
        AlertDialog(
            onDismissRequest = { pendingConsentAction = null },
            icon = { Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = SpeedMedicalBlue) },
            title = {
                Text(if (isAudio) "Дуу хоолой боловсруулах зөвшөөрөл" else "Зураг, видео боловсруулах зөвшөөрөл")
            },
            text = {
                Text(
                    if (isAudio) {
                        "Таны аудио бичлэгийг зөвхөн монгол текст болгон хөрвүүлэх, нөхцөл байдлыг анхан шатанд үнэлэх зорилгоор Gemini AI-д дамжуулна. Түр файлыг шууд устгана. Таны зөвшөөрөлгүйгээр бусад байгууллагад илгээхгүй."
                    } else {
                        "Сонгосон зураг, видеог зөвхөн харагдах аюул, орчны байдлыг тайлбарлах зорилгоор Gemini Vision-д боловсруулна. Эмнэлгийн онош тавихгүй бөгөөд таны зөвшөөрөлгүйгээр байгууллагад дамжуулахгүй."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingConsentAction = null
                        if (isAudio) onGrantAudioConsent() else onGrantMediaConsent()
                        executeAction(action)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpeedNavy)
                ) {
                    Text("Зөвшөөрч байна")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingConsentAction = null }) {
                    Text("Цуцлах")
                }
            }
        )
    }

    // Privacy & Retention Settings Dialog (Section 8)
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Мэдээллийн нууцлал ба хадгалалт") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Аудио, зураг, видеог зөвхөн таны зөвшөөрлөөр боловсруулна. Хувийн бичлэгийг байгууллагад зөвшөөрөлгүй дамжуулахгүй.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    HorizontalDivider(color = SpeedDivider)
                    Text("Хадгалалтын хугацаа:", style = MaterialTheme.typography.labelLarge, color = SpeedNavy)
                    PrivacyRetention.entries.forEach { policy ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSetRetentionPolicy(policy) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.retentionPolicy == policy,
                                onClick = { onSetRetentionPolicy(policy) }
                            )
                            Text(policy.labelMn, style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                        }
                    }
                    HorizontalDivider(color = SpeedDivider)
                    OutlinedButton(
                        onClick = {
                            onClearAllHistory()
                            showPrivacyDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SpeedSosRed)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Яриа ба түр медиаг бүрэн устгах")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showPrivacyDialog = false }) {
                    Text("Хаах")
                }
            }
        )
    }

    // Explicit Consent SOS Handoff Confirmation Dialog (Section 7 & 8)
    if (sosHandoffCategory != null) {
        val cat = sosHandoffCategory!!
        val (_, summary) = buildHandoffSummary()
        AlertDialog(
            onDismissRequest = { sosHandoffCategory = null },
            icon = { Icon(Icons.Filled.Emergency, contentDescription = null, tint = SpeedSosRed) },
            title = { Text("${cat.titleMn} — SOS дамжуулах") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Таны зөвшөөрсөн дараах мэдээллийг л ${cat.orgNameMn} (Demo) руу дамжуулна:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SpeedSurfaceGray
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("• Байршил: ${location.addressMn}", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                            Text("• Нарийвчлал: ±${location.accuracyMeters.toInt()} м", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                            Text("• Товч мэдээлэл: $summary", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                        }
                    }
                    Text(
                        text = "Хувийн аудио/видео бичлэг зөвшөөрөлгүйгээр дамжихгүй. Demo горим тул бодит аврах ажиллагаа эхлүүлэхгүй.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SpeedBrandOrange
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        sosHandoffCategory = null
                        onTriggerSosHandoff(cat, summary)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpeedSosRed)
                ) {
                    Text("Зөвшөөрч SOS илгээх")
                }
            },
            dismissButton = {
                TextButton(onClick = { sosHandoffCategory = null }) {
                    Text("Цуцлах")
                }
            }
        )
    }
}

@Composable
private fun UserChatBubble(
    message: AiChatMessage,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            color = SpeedNavy
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                message.imageThumbnail?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Илгээсэн зураг",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(210.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                message.videoThumbnail?.let { bmp ->
                    Box {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Илгээсэн видео",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(210.dp)
                                .height(130.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SpeedNavy.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "Видео · ${message.videoDurationSeconds ?: 0} сек",
                                style = MaterialTheme.typography.labelSmall,
                                color = SpeedWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (message.audioDurationSeconds != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = SpeedBrandOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Дуу хоолойн бичлэг (${message.audioDurationSeconds} сек)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SpeedWhite
                        )
                    }
                }
                if (message.text.isNotBlank()) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpeedWhite
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatClock(message.timestampMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = SpeedWhite.copy(alpha = 0.65f)
                    )
                    Text(
                        text = "Устгах",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpeedWhite.copy(alpha = 0.78f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onDelete)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AiChatBubble(
    message: AiChatMessage,
    onQuickReply: (String) -> Unit,
    onRequestSos: (EmergencyCategory) -> Unit
) {
    val resp = message.aiResponse
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.95f),
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            color = SpeedWhite,
            border = BorderStroke(
                1.dp,
                if (resp?.isCriticalRedFlag == true) SpeedSosRed.copy(alpha = 0.55f) else SpeedBorder
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    message.errorMessage != null -> {
                        Text(
                            text = "Алдаа: ${message.errorMessage}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpeedSosRed
                        )
                    }
                    resp == null -> {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpeedNavy
                        )
                    }
                    else -> {
                        AiStructuredResponseContent(
                            resp = resp,
                            onQuickReply = onQuickReply,
                            onRequestSos = onRequestSos
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiStructuredResponseContent(
    resp: AiAssistantResponse,
    onQuickReply: (String) -> Unit,
    onRequestSos: (EmergencyCategory) -> Unit
) {
    // Critical Red-Flag Banner — NEVER delay emergency care
    if (resp.isCriticalRedFlag) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SpeedSosRed,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = SpeedWhite, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ЯАРАЛТАЙ АЮУЛТАЙ НӨХЦӨЛ!",
                        style = MaterialTheme.typography.labelLarge,
                        color = SpeedWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Нэмэлт асуултаар цаг алдахгүйгээр нэн даруй ${resp.recommendedCategory.hotline} болон SPEED SOS дуудна уу.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpeedWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onRequestSos(resp.recommendedCategory) },
                    colors = ButtonDefaults.buttonColors(containerColor = SpeedWhite, contentColor = SpeedSosRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SPEED SOS одоо илгээх", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Audio Transcription Box
    if (resp.transcript.isNotBlank()) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = SpeedMedicalBlueContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Ярианаас хөрвүүлсэн текст:",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpeedMedicalBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "“${resp.transcript}”",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpeedNavy
                )
            }
        }
    }

    // Concise Summary
    Text(
        text = resp.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = SpeedNavy,
        fontWeight = FontWeight.Medium
    )

    // Strict Observation vs Hypothesis Separation (Section 3)
    if (resp.observedFacts.isNotEmpty() || resp.hypotheses.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SpeedSurfaceGray,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (resp.observedFacts.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, tint = SpeedMedicalBlue, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Ажиглагдсан бодит мэдээлэл:", style = MaterialTheme.typography.labelSmall, color = SpeedMedicalBlue, fontWeight = FontWeight.Bold)
                    }
                    resp.observedFacts.forEach { f ->
                        Text("• $f", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                    }
                }
                if (resp.hypotheses.isNotEmpty()) {
                    Text("Болзошгүй таамаглал (онош биш):", style = MaterialTheme.typography.labelSmall, color = SpeedBrandOrange, fontWeight = FontWeight.Bold)
                    resp.hypotheses.forEach { h ->
                        Text("• $h", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }

    // Warning Signs
    if (resp.warningSigns.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Анхаарах аюултай шинж тэмдэг:", style = MaterialTheme.typography.labelMedium, color = SpeedSosRed, fontWeight = FontWeight.Bold)
            resp.warningSigns.forEach { w ->
                Text("• $w", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
            }
        }
    }

    // Safe Steps (DO)
    if (resp.safeSteps.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SpeedSuccessGreenContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Аюулгүй алхмууд:", style = MaterialTheme.typography.labelMedium, color = SpeedSuccessGreen, fontWeight = FontWeight.Bold)
                resp.safeSteps.forEachIndexed { i, step ->
                    Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                }
            }
        }
    }

    // Don'ts
    if (resp.dontSteps.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SpeedSosRedContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Хийж болохгүй үйлдлүүд:", style = MaterialTheme.typography.labelMedium, color = SpeedSosRed, fontWeight = FontWeight.Bold)
                resp.dontSteps.forEach { d ->
                    Text("✕ $d", style = MaterialTheme.typography.bodySmall, color = SpeedNavy)
                }
            }
        }
    }

    // Illustrated First-Aid Visual Guides (Section 5)
    val guides = FirstAidLibrary.findByIds(resp.recommendedGuideIds)
    if (guides.isNotEmpty()) {
        guides.forEach { guide ->
            FirstAidVisualCard(guide = guide)
        }
    }

    // When to seek professional help
    if (resp.whenToCallPro.isNotBlank()) {
        Text(
            text = "Мэргэжлийн тусламж: ${resp.whenToCallPro}",
            style = MaterialTheme.typography.bodySmall,
            color = SpeedNavy,
            fontWeight = FontWeight.Medium
        )
    }

    // Follow-up Questions (hidden on critical red flag so help isn't delayed)
    if (!resp.isCriticalRedFlag && resp.followUpQuestions.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Тодруулах асуулт:",
                style = MaterialTheme.typography.labelMedium,
                color = SpeedMedicalBlue,
                fontWeight = FontWeight.Bold
            )
            resp.followUpQuestions.forEach { q ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onQuickReply(q) },
                    shape = RoundedCornerShape(10.dp),
                    color = SpeedMedicalBlueContainer
                ) {
                    Text(
                        text = q,
                        style = MaterialTheme.typography.bodySmall,
                        color = SpeedNavy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    // Explicit Medical Disclaimer
    HorizontalDivider(color = SpeedDivider)
    Text(
        text = resp.disclaimer,
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted
    )
}

@Composable
private fun AttachmentChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = SpeedNavy)
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Close, contentDescription = "Авах", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun MediaActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SpeedNavy)
    }
}

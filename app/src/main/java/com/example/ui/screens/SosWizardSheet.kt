package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AiTriageState
import com.example.data.CallPriority
import com.example.data.EmergencyCallRecord
import com.example.data.EmergencyCategory
import com.example.data.LocationState
import com.example.ui.components.AiTriagePanel
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.SpeedDemoDisclaimerBanner
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSuccessGreenContainer
import com.example.ui.theme.SpeedSurfaceGray
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextSecondary

private enum class SosWizardStep {
    CATEGORY, DETAILS, CONFIRM, SENT
}

@Composable
fun SosWizardScreen(
    phoneNumber: String,
    location: LocationState,
    aiState: AiTriageState,
    checkDuplicate: (EmergencyCategory) -> EmergencyCallRecord?,
    onAnalyzeDraft: (EmergencyCategory, String) -> Unit,
    onClearDraftAi: () -> Unit,
    onSubmitSos: (EmergencyCategory, String, String?, CallPriority?) -> EmergencyCallRecord,
    onClose: () -> Unit,
    onTrackCall: () -> Unit,
    onOpenOrgDashboard: (String) -> Unit
) {
    var step by remember { mutableStateOf(SosWizardStep.CATEGORY) }
    var selectedCategory by remember { mutableStateOf(EmergencyCategory.MEDICAL) }
    var description by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var duplicateWarningCall by remember { mutableStateOf<EmergencyCallRecord?>(null) }
    var submittedCall by remember { mutableStateOf<EmergencyCallRecord?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        pickedPhotoUri = uri
    }

    BackHandler {
        when (step) {
            SosWizardStep.CATEGORY, SosWizardStep.SENT -> {
                onClearDraftAi()
                onClose()
            }
            SosWizardStep.DETAILS -> step = SosWizardStep.CATEGORY
            SosWizardStep.CONFIRM -> step = SosWizardStep.DETAILS
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpeedSurfaceGray)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Bar
        Surface(
            color = SpeedWhite,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        when (step) {
                            SosWizardStep.CATEGORY, SosWizardStep.SENT -> {
                                onClearDraftAi()
                                onClose()
                            }
                            SosWizardStep.DETAILS -> step = SosWizardStep.CATEGORY
                            SosWizardStep.CONFIRM -> step = SosWizardStep.DETAILS
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (step == SosWizardStep.CATEGORY || step == SosWizardStep.SENT) {
                            Icons.Filled.Close
                        } else {
                            Icons.AutoMirrored.Filled.ArrowBack
                        },
                        contentDescription = "Буцах",
                        tint = SpeedNavy
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (step) {
                            SosWizardStep.CATEGORY -> "Тусламжийн төрөл сонгох"
                            SosWizardStep.DETAILS -> selectedCategory.titleMn
                            SosWizardStep.CONFIRM -> "SOS дуудлага баталгаажуулах"
                            SosWizardStep.SENT -> "Дуудлага амжилттай дамжлаа"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = SpeedNavy
                    )
                    if (step != SosWizardStep.SENT) {
                        Text(
                            text = "Алхам ${step.ordinal + 1} / 3",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step != SosWizardStep.SENT) {
                SpeedDemoDisclaimerBanner()
            }

            when (step) {
                SosWizardStep.CATEGORY -> {
                    Text(
                        text = "Ямар төрлийн шуурхай тусламж хэрэгтэй вэ?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SpeedNavy
                    )
                    EmergencyCategory.entries.forEach { category ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedCategory = category
                                    duplicateWarningCall = checkDuplicate(category)
                                    onClearDraftAi()
                                    step = SosWizardStep.DETAILS
                                }
                                .testTag("category_${category.name.lowercase()}"),
                            shape = RoundedCornerShape(16.dp),
                            color = SpeedWhite,
                            border = BorderStroke(1.dp, category.color.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(category.containerColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = category.titleMn,
                                        tint = category.color,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = category.titleMn,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SpeedNavy
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = category.containerColor
                                        ) {
                                            Text(
                                                text = category.hotline,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = category.color,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = category.descriptionMn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                SosWizardStep.DETAILS -> {
                    if (duplicateWarningCall != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = SpeedSosRedContainer,
                            border = BorderStroke(1.dp, SpeedSosRed.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = SpeedSosRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Давхар дуудлагын анхааруулга",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SpeedSosRed
                                    )
                                    Text(
                                        text = "Та саяхан ${duplicateWarningCall!!.id} дуудлага илгээсэн байна. Хэрэв шинэ нөхцөл байдал бол үргэлжлүүлж болно.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SpeedNavy
                                    )
                                }
                            }
                        }
                    }

                    // Auto-attached metadata card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SpeedMedicalBlue, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Автоматаар хавсаргах мэдээлэл", style = MaterialTheme.typography.titleSmall, color = SpeedNavy)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            InfoKeyValueRow("Байгууллага", selectedCategory.orgNameMn, selectedCategory.color)
                            InfoKeyValueRow("Хаяг", location.addressMn)
                            InfoKeyValueRow("Нарийвчлал", "±${location.accuracyMeters.toInt()} метр")
                            InfoKeyValueRow("Утас", phoneNumber)
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Нэмэлт тайлбар (нөхцөл байдал)") },
                        placeholder = { Text("Жишээ: 3-р давхарт утаа гарч байна, 2 хүн байна...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_description_input")
                    )

                    // Zero-permission Android Photo Picker
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Зураг хавсаргах (заавал биш)",
                                style = MaterialTheme.typography.titleSmall,
                                color = SpeedNavy
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (pickedPhotoUri != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    AsyncImage(
                                        model = pickedPhotoUri,
                                        contentDescription = "Хавсаргасан зураг",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    IconButton(
                                        onClick = { pickedPhotoUri = null },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .background(SpeedNavy.copy(alpha = 0.7f), CircleShape)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Устгах", tint = SpeedWhite)
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Галерейгаас зураг сонгох")
                                }
                            }
                        }
                    }

                    // Live Gemini AI pre-triage panel
                    AiTriagePanel(
                        state = aiState,
                        title = "AI урьдчилсан үнэлгээ (Gemini)",
                        actionButtonText = "AI-р нөхцөл байдал шалгах",
                        onAnalyzeClick = { onAnalyzeDraft(selectedCategory, description) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { step = SosWizardStep.CONFIRM },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sos_next_confirm_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SpeedSosRed),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Баталгаажуулах алхам руу", fontWeight = FontWeight.Bold)
                    }
                }

                SosWizardStep.CONFIRM -> {
                    val suggestedPriority = (aiState as? AiTriageState.Success)?.result?.suggestedPriority
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.5.dp, SpeedSosRed.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "SOS дуудлага илгээхэд бэлэн",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SpeedNavy
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = SpeedDivider)
                            Spacer(modifier = Modifier.height(10.dp))
                            InfoKeyValueRow("Тусламжийн төрөл", selectedCategory.titleMn, selectedCategory.color)
                            InfoKeyValueRow("Хүлээн авах байгууллага", selectedCategory.orgNameMn)
                            InfoKeyValueRow("Утасны дугаар", phoneNumber)
                            InfoKeyValueRow("Байршил", location.addressMn)
                            InfoKeyValueRow("Координат", "%.4f, %.4f".format(location.latitude, location.longitude))
                            InfoKeyValueRow("Нарийвчлал", "±${location.accuracyMeters.toInt()} м")
                            if (suggestedPriority != null) {
                                InfoKeyValueRow("AI санал түвшин", suggestedPriority.labelMn, suggestedPriority.color)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Тайлбар: ${description.ifBlank { "Тайлбар оруулаагүй" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val priority = (aiState as? AiTriageState.Success)?.result?.suggestedPriority
                            submittedCall = onSubmitSos(
                                selectedCategory,
                                description,
                                pickedPhotoUri?.toString(),
                                priority
                            )
                            step = SosWizardStep.SENT
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("sos_submit_final_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SpeedSosRed),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SOS ДУУДЛАГА ИЛГЭЭХ (DEMO)", fontWeight = FontWeight.Bold)
                    }
                }

                SosWizardStep.SENT -> {
                    val call = submittedCall
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedSuccessGreen.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(SpeedSuccessGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Амжилттай",
                                    tint = SpeedSuccessGreen,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "SOS дуудлага амжилттай дамжлаа",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SpeedNavy,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (call != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SpeedSurfaceGray
                                ) {
                                    Text(
                                        text = "Дуудлагын ID: ${call.id}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SpeedNavy,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "${call.category.orgNameMn}-ийн хяналтын самбарт бодит цагаар илгээгдлээ.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    onClearDraftAi()
                                    onTrackCall()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = SpeedNavy),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Дуудлагын явц харах")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (call != null) {
                                OutlinedButton(
                                    onClick = {
                                        onClearDraftAi()
                                        onOpenOrgDashboard(call.organizationId)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Байгууллагын самбарт шалгах")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiTriageResult
import com.example.data.AiTriageState
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedMedicalBlueContainer
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextSecondary

@Composable
fun AiTriagePanel(
    state: AiTriageState,
    title: String = "AI Туслах шинжилгээ (Gemini)",
    actionButtonText: String = "AI шинжилгээ хийх",
    onAnalyzeClick: () -> Unit,
    onApplyPriority: ((AiTriageResult) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SpeedWhite,
        border = BorderStroke(1.dp, SpeedMedicalBlue.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SpeedMedicalBlueContainer
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = SpeedMedicalBlue,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SpeedNavy
                    )
                    Text(
                        text = "Ангилах · Яаралтай түвшин · Дутуу мэдээлэл",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (state) {
                is AiTriageState.Idle -> {
                    Button(
                        onClick = onAnalyzeClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_analyze_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SpeedMedicalBlue,
                            contentColor = SpeedWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = actionButtonText)
                    }
                }

                is AiTriageState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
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

                is AiTriageState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SpeedSosRedContainer
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = SpeedSosRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI шинжилгээнд алдаа гарлаа",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SpeedSosRed
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = SpeedNavy
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onAnalyzeClick,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Дахин оролдох")
                            }
                        }
                    }
                }

                is AiTriageState.Success -> {
                    val res = state.result
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Санал болгох төрөл",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = res.suggestedCategory.titleMn,
                                style = MaterialTheme.typography.titleSmall,
                                color = res.suggestedCategory.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        PriorityBadge(res.suggestedPriority)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = SpeedDivider)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Товч дүгнэлт",
                        style = MaterialTheme.typography.labelMedium,
                        color = SpeedNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = res.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpeedNavy
                    )

                    if (res.missingInfo.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Тодруулах шаардлагатай дутуу мэдээлэл:",
                            style = MaterialTheme.typography.labelMedium,
                            color = SpeedNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                        res.missingInfo.forEach { item ->
                            Text(
                                text = "• $item",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (res.operatorAdvice.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Операторт өгөх зөвлөмж:",
                            style = MaterialTheme.typography.labelMedium,
                            color = SpeedNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = res.operatorAdvice,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    if (res.citizenFirstAidTip.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SpeedMedicalBlueContainer
                        ) {
                            Text(
                                text = "Иргэнд: ${res.citizenFirstAidTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SpeedNavy,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                    }

                    if (onApplyPriority != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onApplyPriority(res) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SpeedNavy),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Санал болгосон түвшинг хэрэглэх")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = res.disclaimer,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

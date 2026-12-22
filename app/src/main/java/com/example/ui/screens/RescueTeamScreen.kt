package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CallStatus
import com.example.data.EmergencyCallRecord
import com.example.data.LocationTracker
import com.example.data.RescueTeam
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.MongoliaTacticalMap
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedPoliceBlue
import com.example.ui.theme.SpeedRescueTeal
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSuccessGreenContainer
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun RescueTeamScreen(
    teams: List<RescueTeam>,
    selectedTeamId: String,
    calls: List<EmergencyCallRecord>,
    onSelectTeam: (String) -> Unit,
    onUpdateCallStatus: (callId: String, status: CallStatus, actorName: String, report: String?) -> Unit,
    onContactOperator: (String) -> Unit
) {
    val activeTeam = teams.firstOrNull { it.id == selectedTeamId } ?: teams.first()
    val assignedCall = remember(calls, activeTeam) {
        calls.firstOrNull { it.id == activeTeam.currentCallId && it.status != CallStatus.RESOLVED }
            ?: calls.firstOrNull { it.assignedTeamId == activeTeam.id && it.status != CallStatus.RESOLVED }
    }
    val completedCalls = remember(calls, activeTeam) {
        calls.filter { it.assignedTeamId == activeTeam.id && it.status == CallStatus.RESOLVED }
    }
    var reportText by remember(assignedCall?.id) {
        mutableStateOf(assignedCall?.resolutionReport.orEmpty())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Team switcher
        item {
            Text(
                text = "Аврах багийн бүртгэл сонгох",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(teams, key = { it.id }) { team ->
                    val selected = team.id == activeTeam.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTeam(team.id) },
                        label = { Text(team.nameMn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SpeedNavy,
                            selectedLabelColor = SpeedWhite
                        )
                    )
                }
            }
        }

        // Team Identity Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SpeedNavy
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(SpeedWhite.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = SpeedWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeTeam.nameMn, style = MaterialTheme.typography.titleLarge, color = SpeedWhite)
                        Text(
                            "${activeTeam.leaderNameMn} · ${activeTeam.vehicleLabelMn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SpeedWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            "${activeTeam.areaNameMn} · ${activeTeam.phoneNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpeedWhite.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }

        // Active Mission Card
        if (assignedCall != null) {
            val distanceKm = LocationTracker.haversineMeters(
                activeTeam.latitude,
                activeTeam.longitude,
                assignedCall.latitude,
                assignedCall.longitude
            ) / 1000.0
            val etaMin = (distanceKm * 2.5).toInt().coerceAtLeast(3)

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SpeedWhite,
                    border = BorderStroke(1.5.dp, assignedCall.category.color.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ИДЭВХТЭЙ ДААЛГАВАР",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedMedicalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = assignedCall.id,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SpeedNavy
                                )
                            }
                            StatusBadge(assignedCall.status)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PriorityBadge(assignedCall.priority)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFEAF3FD)
                            ) {
                                Text(
                                    text = "Зай: ${String.format("%.1f", distanceKm)} км · ~$etaMin мин",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedMedicalBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        MongoliaTacticalMap(
                            height = 175.dp,
                            focusLatitude = assignedCall.latitude,
                            focusLongitude = assignedCall.longitude,
                            calls = listOf(assignedCall),
                            teams = listOf(activeTeam),
                            routeFromTeam = activeTeam,
                            routeToCall = assignedCall,
                            titleOverlay = "Чиглэл: Баг → Ослын газар"
                        )

                        InfoKeyValueRow("Төрөл", assignedCall.category.titleMn, assignedCall.category.color)
                        InfoKeyValueRow("Иргэн", assignedCall.callerName)
                        InfoKeyValueRow("Утас", assignedCall.phoneNumber)
                        InfoKeyValueRow("Хаяг", assignedCall.address)
                        Text(
                            text = "Тайлбар: ${assignedCall.description}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpeedNavy
                        )

                        HorizontalDivider(color = SpeedDivider)

                        // Step-by-step operational status actions
                        Text(
                            text = "Даалгаврын төлөв шинэчлэх",
                            style = MaterialTheme.typography.titleSmall,
                            color = SpeedNavy
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onUpdateCallStatus(
                                        assignedCall.id,
                                        CallStatus.EN_ROUTE,
                                        activeTeam.leaderNameMn,
                                        null
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("team_en_route_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SpeedPoliceBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Хөдөллөө")
                            }
                            Button(
                                onClick = {
                                    onUpdateCallStatus(
                                        assignedCall.id,
                                        CallStatus.ON_SCENE,
                                        activeTeam.leaderNameMn,
                                        null
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("team_on_scene_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SpeedRescueTeal),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Очлоо")
                            }
                        }

                        OutlinedButton(
                            onClick = { onContactOperator(assignedCall.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Диспетчер оператортой холбогдох")
                        }

                        OutlinedTextField(
                            value = reportText,
                            onValueChange = { reportText = it },
                            label = { Text("Үйл ажиллагааны тайлан") },
                            placeholder = { Text("Авсан арга хэмжээ, иргэний биеийн байдал, хүргэсэн газар...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("team_report_input")
                        )

                        Button(
                            onClick = {
                                val finalNote = reportText.trim()
                                    .ifBlank { "${activeTeam.nameMn} дуудлагыг амжилттай шийдвэрлэлээ." }
                                onUpdateCallStatus(
                                    assignedCall.id,
                                    CallStatus.RESOLVED,
                                    activeTeam.leaderNameMn,
                                    finalNote
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("team_resolve_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SpeedSuccessGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Тайлан илгээж дуусгах", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SpeedSuccessGreenContainer,
                    border = BorderStroke(1.dp, SpeedSuccessGreen.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SpeedSuccessGreen,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Баг одоогоор бэлэн байдалд байна",
                            style = MaterialTheme.typography.titleMedium,
                            color = SpeedNavy
                        )
                        Text(
                            text = "Байгууллагын диспетчер шинэ дуудлага томилоход энд бодит цагаар гарч ирнэ.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Completed / Historical missions for team
        if (completedCalls.isNotEmpty()) {
            item {
                SectionHeader(title = "Гүйцэтгэсэн дуудлагууд (${completedCalls.size})")
            }
            items(completedCalls, key = { it.id }) { done ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SpeedWhite,
                    border = BorderStroke(1.dp, SpeedBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(done.id, style = MaterialTheme.typography.labelSmall, color = SpeedNavy, fontWeight = FontWeight.Bold)
                            Text(formatTimeAgo(done.updatedAtMillis), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(done.address, style = MaterialTheme.typography.titleSmall, color = SpeedNavy)
                        if (done.resolutionReport.isNotBlank()) {
                            Text(
                                text = done.resolutionReport,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SpeedWhite,
                border = BorderStroke(1.dp, SpeedBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Phone, contentDescription = null, tint = SpeedNavy, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Тоног төхөөрөмж: ${activeTeam.equipmentSummaryMn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

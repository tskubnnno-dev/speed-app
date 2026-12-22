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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CallStatus
import com.example.data.EmergencyCallRecord
import com.example.data.RescueTeam
import com.example.data.SpeedNotification
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun CitizenCallsScreen(
    calls: List<EmergencyCallRecord>,
    teams: List<RescueTeam>,
    notifications: List<SpeedNotification>,
    onMarkAllRead: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val teamsById = remember(teams) { teams.associateBy { it.id } }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SpeedWhite,
            contentColor = SpeedNavy
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Миний дуудлага (${calls.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    val unread = notifications.count { !it.isRead }
                    Text(if (unread > 0) "Мэдэгдэл ($unread)" else "Мэдэгдэл")
                }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(calls, key = { it.id }) { call ->
                    val assignedTeam = call.assignedTeamId?.let { teamsById[it] }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = call.id,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusBadge(call.status)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = call.category.icon,
                                    contentDescription = null,
                                    tint = call.category.color,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = call.category.titleMn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SpeedNavy
                                )
                                PriorityBadge(call.priority)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = call.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${call.address} · ${formatTimeAgo(call.createdAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            if (assignedTeam != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SpeedSuccessGreen.copy(alpha = 0.08f)
                                ) {
                                    Text(
                                        text = "Хариуцсан баг: ${assignedTeam.nameMn} (${assignedTeam.leaderNameMn})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SpeedSuccessGreen,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (call.resolutionReport.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Тайлан: ${call.resolutionReport}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpeedNavy
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = SpeedDivider)
                            Spacer(modifier = Modifier.height(10.dp))
                            CallStatusStepper(currentStatus = call.status)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Сүүлийн мэдэгдлүүд",
                            style = MaterialTheme.typography.titleMedium,
                            color = SpeedNavy
                        )
                        TextButton(onClick = onMarkAllRead) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Бүгдийг уншсан")
                        }
                    }
                }
                items(notifications, key = { it.id }) { notif ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (notif.isRead) SpeedWhite else SpeedMedicalBlue.copy(alpha = 0.06f),
                        border = BorderStroke(
                            1.dp,
                            if (notif.isRead) SpeedBorder else SpeedMedicalBlue.copy(alpha = 0.28f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            val dotColor = if (notif.status == "ESCALATION") SpeedSosRed else SpeedMedicalBlue
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(dotColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = dotColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SpeedNavy
                                    )
                                    Text(
                                        text = formatTimeAgo(notif.createdAtMillis),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallStatusStepper(currentStatus: CallStatus) {
    val steps = listOf(
        CallStatus.SENT,
        CallStatus.RECEIVED,
        CallStatus.ASSIGNED,
        CallStatus.EN_ROUTE,
        CallStatus.ON_SCENE,
        CallStatus.RESOLVED
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, step ->
            val completed = currentStatus.stepIndex >= step.stepIndex
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (completed) SpeedSuccessGreen else SpeedDivider),
                contentAlignment = Alignment.Center
            ) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = step.labelMn,
                        tint = SpeedWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(if (currentStatus.stepIndex > step.stepIndex) SpeedSuccessGreen else SpeedDivider)
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Илгээсэн", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text("Баг", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text("Замдаа", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text("Дууссан", style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

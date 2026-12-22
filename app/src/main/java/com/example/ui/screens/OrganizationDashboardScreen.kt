package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiTriageResult
import com.example.data.AiTriageState
import com.example.data.CallStatus
import com.example.data.EmergencyCallRecord
import com.example.data.LocationTracker
import com.example.data.Organization
import com.example.data.RescueTeam
import com.example.ui.components.AiTriagePanel
import com.example.ui.components.EscalationAlertChip
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.MongoliaTacticalMap
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatClock
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedFireOrange
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSuccessGreenContainer
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

private enum class OrgCallFilter(val labelMn: String) {
    ALL("Бүгд"),
    NEW("Шинэ"),
    ACTIVE("Идэвхтэй"),
    RESOLVED("Шийдвэрлэсэн")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizationDashboardScreen(
    organizations: List<Organization>,
    selectedOrgId: String,
    calls: List<EmergencyCallRecord>,
    teams: List<RescueTeam>,
    aiStates: Map<String, AiTriageState>,
    onSelectOrg: (String) -> Unit,
    onUpdateStatus: (callId: String, newStatus: CallStatus) -> Unit,
    onAssignTeam: (callId: String, teamId: String) -> Unit,
    onAnalyzeCall: (EmergencyCallRecord) -> Unit,
    onApplyAiPriority: (String, AiTriageResult) -> Unit,
    onJumpToTeamWorkspace: (String) -> Unit
) {
    val selectedOrg = organizations.firstOrNull { it.id == selectedOrgId } ?: organizations.first()
    val orgCalls = remember(calls, selectedOrgId) {
        calls.filter { it.organizationId == selectedOrgId }
    }
    val orgTeams = remember(teams, selectedOrgId) {
        teams.filter { it.organizationId == selectedOrgId }
    }
    var filter by remember { mutableStateOf(OrgCallFilter.ALL) }
    var inspectedCallId by remember { mutableStateOf<String?>(null) }

    val filteredCalls = remember(orgCalls, filter) {
        when (filter) {
            OrgCallFilter.ALL -> orgCalls
            OrgCallFilter.NEW -> orgCalls.filter { it.status == CallStatus.SENT }
            OrgCallFilter.ACTIVE -> orgCalls.filter {
                it.status in setOf(
                    CallStatus.RECEIVED,
                    CallStatus.REVIEWING,
                    CallStatus.ASSIGNED,
                    CallStatus.EN_ROUTE,
                    CallStatus.ON_SCENE
                )
            }
            OrgCallFilter.RESOLVED -> orgCalls.filter { it.status == CallStatus.RESOLVED }
        }
    }

    val newCount = orgCalls.count { it.status == CallStatus.SENT }
    val receivedCount = orgCalls.count { it.status == CallStatus.RECEIVED || it.status == CallStatus.REVIEWING }
    val activeCount = orgCalls.count {
        it.status == CallStatus.ASSIGNED || it.status == CallStatus.EN_ROUTE || it.status == CallStatus.ON_SCENE
    }
    val resolvedCount = orgCalls.count { it.status == CallStatus.RESOLVED }
    val availableTeamCount = orgTeams.count { it.available }
    val escalatedCalls = orgCalls.filter { it.isEscalated && it.status == CallStatus.SENT }

    val inspectedCall = inspectedCallId?.let { id -> calls.firstOrNull { it.id == id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Organization switcher chips (5 modular orgs)
        item {
            Text(
                text = "Хяналтын систем сонгох",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(organizations, key = { it.id }) { org ->
                    val isSelected = org.id == selectedOrgId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectOrg(org.id) },
                        label = {
                            Text(
                                text = org.shortNameMn,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = org.category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = org.category.color,
                            selectedLabelColor = SpeedWhite,
                            selectedLeadingIconColor = SpeedWhite
                        ),
                        modifier = Modifier.testTag("org_chip_${org.id}")
                    )
                }
            }
        }

        // Organization banner card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SpeedNavy
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedOrg.nameMn,
                                style = MaterialTheme.typography.titleLarge,
                                color = SpeedWhite
                            )
                            Text(
                                text = selectedOrg.activeRegionMn,
                                style = MaterialTheme.typography.bodySmall,
                                color = SpeedWhite.copy(alpha = 0.78f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = selectedOrg.category.color
                        ) {
                            Text(
                                text = selectedOrg.hotline,
                                style = MaterialTheme.typography.titleMedium,
                                color = SpeedWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = null,
                            tint = SpeedWhite.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedOrg.equipmentNoteMn,
                            style = MaterialTheme.typography.bodySmall,
                            color = SpeedWhite.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Escalation Warning Banner
        if (escalatedCalls.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { inspectedCallId = escalatedCalls.first().id },
                    shape = RoundedCornerShape(14.dp),
                    color = SpeedSosRedContainer,
                    border = BorderStroke(1.dp, SpeedSosRed.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = SpeedSosRed)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ахлах ажилтанд анхааруулга (${escalatedCalls.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = SpeedSosRed
                            )
                            Text(
                                text = "${escalatedCalls.first().id} дуудлагыг хугацаанд нь хүлээн аваагүй байна. Шалгах бол дарна уу.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SpeedNavy
                            )
                        }
                    }
                }
            }
        }

        // KPI Metrics Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item { KpiCard("Шинэ", newCount, SpeedSosRed) }
                item { KpiCard("Хүлээн авсан", receivedCount, SpeedFireOrange) }
                item { KpiCard("Идэвхтэй", activeCount, SpeedMedicalBlue) }
                item { KpiCard("Шийдвэрлэсэн", resolvedCount, SpeedSuccessGreen) }
                item { KpiCard("Боломжит баг", availableTeamCount, SpeedNavy) }
            }
        }

        // Tactical Live Map
        item {
            MongoliaTacticalMap(
                height = 190.dp,
                calls = orgCalls,
                teams = orgTeams,
                focusLatitude = orgCalls.firstOrNull()?.latitude ?: 47.9188,
                focusLongitude = orgCalls.firstOrNull()?.longitude ?: 106.9177,
                titleOverlay = "${selectedOrg.shortNameMn} · Шууд байршил",
                onMarkerClick = { call -> inspectedCallId = call.id }
            )
        }

        // Call list filter row
        item {
            SectionHeader(title = "Дуудлагын жагсаалт (${filteredCalls.size})")
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OrgCallFilter.entries) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.labelMn) }
                    )
                }
            }
        }

        // Call cards
        items(filteredCalls, key = { it.id }) { call ->
            val team = call.assignedTeamId?.let { tid -> teams.firstOrNull { it.id == tid } }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { inspectedCallId = call.id }
                    .testTag("org_call_card_${call.id}"),
                shape = RoundedCornerShape(16.dp),
                color = SpeedWhite,
                border = BorderStroke(
                    1.dp,
                    if (call.isEscalated && call.status == CallStatus.SENT) SpeedSosRed.copy(alpha = 0.55f) else SpeedBorder
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = call.id,
                                style = MaterialTheme.typography.labelSmall,
                                color = SpeedNavy,
                                fontWeight = FontWeight.Bold
                            )
                            if (call.isEscalated && call.status == CallStatus.SENT) {
                                EscalationAlertChip()
                            }
                            if (call.description.contains("AI товч дүгнэлт") || call.description.contains("SPEED AI")) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SpeedMedicalBlue.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = SpeedMedicalBlue,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "AI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SpeedMedicalBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        StatusBadge(call.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = call.callerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = SpeedNavy
                        )
                        PriorityBadge(call.priority)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = call.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = call.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatTimeAgo(call.createdAtMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    if (team != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Баг: ${team.nameMn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SpeedSuccessGreen
                        )
                    }
                }
            }
        }

        // Available Rescue Teams Roster
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "Байгууллагын аврах багууд (${orgTeams.size})")
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                orgTeams.forEach { team ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onJumpToTeamWorkspace(team.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (team.available) SpeedSuccessGreenContainer else SpeedMedicalBlue.copy(alpha = 0.12f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DirectionsCar,
                                    contentDescription = null,
                                    tint = if (team.available) SpeedSuccessGreen else SpeedMedicalBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(team.nameMn, style = MaterialTheme.typography.titleSmall, color = SpeedNavy)
                                Text(
                                    "${team.leaderNameMn} · ${team.vehicleLabelMn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    team.equipmentSummaryMn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (team.available) SpeedSuccessGreenContainer else Color(0xFFFFF3E0)
                            ) {
                                Text(
                                    text = if (team.available) "Боломжит" else "Ажиллагаанд",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (team.available) SpeedSuccessGreen else SpeedFireOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Compact Statistics Card
        item {
            val rate = if (orgCalls.isNotEmpty()) resolvedCount.toFloat() / orgCalls.size else 0f
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SpeedWhite,
                border = BorderStroke(1.dp, SpeedBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Тайлан, статистик",
                        style = MaterialTheme.typography.titleMedium,
                        color = SpeedNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoKeyValueRow("Нийт бүртгэгдсэн дуудлага", "${orgCalls.size}")
                    InfoKeyValueRow("Шийдвэрлэлтийн хувь", "${(rate * 100).toInt()}%", SpeedSuccessGreen)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { rate },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SpeedSuccessGreen,
                        trackColor = SpeedDivider
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Call Detail & Dispatch Bottom Sheet
    if (inspectedCall != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedCallId = null },
            sheetState = sheetState,
            containerColor = SpeedWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = inspectedCall.id,
                            style = MaterialTheme.typography.titleLarge,
                            color = SpeedNavy
                        )
                        Text(
                            text = inspectedCall.category.titleMn,
                            style = MaterialTheme.typography.bodySmall,
                            color = inspectedCall.category.color,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = { inspectedCallId = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Хаах")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(inspectedCall.status)
                    PriorityBadge(inspectedCall.priority)
                    if (inspectedCall.description.contains("AI товч дүгнэлт") || inspectedCall.description.contains("SPEED AI")) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SpeedMedicalBlue.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = SpeedMedicalBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "AI туслахаас ирсэн",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedMedicalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF4F6F8)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        InfoKeyValueRow("Иргэний нэр", inspectedCall.callerName)
                        InfoKeyValueRow("Утас", inspectedCall.phoneNumber)
                        InfoKeyValueRow("Хаяг", inspectedCall.address)
                        InfoKeyValueRow(
                            "Координат",
                            "%.4f, %.4f".format(inspectedCall.latitude, inspectedCall.longitude)
                        )
                        InfoKeyValueRow("Нарийвчлал", "±${inspectedCall.locationAccuracy.toInt()} метр")
                        InfoKeyValueRow("Үүссэн цаг", formatClock(inspectedCall.createdAtMillis))
                        if (inspectedCall.fireRiskLevel.isNotBlank()) {
                            InfoKeyValueRow("Галын эрсдэл", inspectedCall.fireRiskLevel, SpeedFireOrange)
                        }
                        if (inspectedCall.caseClassification.isNotBlank()) {
                            InfoKeyValueRow("Хэргийн ангилал", inspectedCall.caseClassification)
                        }
                        if (inspectedCall.weatherRisk.isNotBlank()) {
                            InfoKeyValueRow("Аюулын нөхцөл", inspectedCall.weatherRisk)
                        }
                    }
                }

                Text(
                    text = "Дуудлагын тайлбар: ${inspectedCall.description}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SpeedNavy
                )

                // Live Gemini AI Dispatcher Assistant
                AiTriagePanel(
                    state = aiStates[inspectedCall.id] ?: AiTriageState.Idle,
                    title = "AI Диспетчерийн туслах (Gemini)",
                    actionButtonText = "Дуудлагын товч мэдээлэл бэлтгэх",
                    onAnalyzeClick = { onAnalyzeCall(inspectedCall) },
                    onApplyPriority = { res -> onApplyAiPriority(inspectedCall.id, res) }
                )

                // Action buttons
                if (inspectedCall.status == CallStatus.SENT) {
                    Button(
                        onClick = { onUpdateStatus(inspectedCall.id, CallStatus.RECEIVED) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("accept_call_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = SpeedFireOrange),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Дуудлагыг хүлээн авах")
                    }
                }
                if (inspectedCall.status == CallStatus.RECEIVED) {
                    OutlinedButton(
                        onClick = { onUpdateStatus(inspectedCall.id, CallStatus.REVIEWING) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Шалгаж эхлэх төлөв рүү шилжүүлэх")
                    }
                }

                // Assign Rescue Team Section
                HorizontalDivider(color = SpeedDivider)
                Text(
                    text = "Ойр байгаа боломжит баг томилох",
                    style = MaterialTheme.typography.titleMedium,
                    color = SpeedNavy
                )
                val sortedTeams = remember(teams, inspectedCall) {
                    teams.sortedBy {
                        val sameOrgBonus = if (it.organizationId == inspectedCall.organizationId) 0.0 else 100000.0
                        val availBonus = if (it.available) 0.0 else 50000.0
                        LocationTracker.haversineMeters(
                            inspectedCall.latitude,
                            inspectedCall.longitude,
                            it.latitude,
                            it.longitude
                        ) + sameOrgBonus + availBonus
                    }
                }
                sortedTeams.take(4).forEach { team ->
                    val distKm = LocationTracker.haversineMeters(
                        inspectedCall.latitude,
                        inspectedCall.longitude,
                        team.latitude,
                        team.longitude
                    ) / 1000.0
                    val isAssignedHere = inspectedCall.assignedTeamId == team.id
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isAssignedHere) SpeedSuccessGreenContainer else Color(0xFFF4F6F8),
                        border = BorderStroke(
                            1.dp,
                            if (isAssignedHere) SpeedSuccessGreen else SpeedBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Groups,
                                contentDescription = null,
                                tint = if (team.available) SpeedSuccessGreen else SpeedMedicalBlue
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(team.nameMn, style = MaterialTheme.typography.titleSmall, color = SpeedNavy)
                                Text(
                                    "${String.format("%.1f", distKm)} км · ${team.areaNameMn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (isAssignedHere) {
                                Text(
                                    "Томилогдсон",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedSuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Button(
                                    onClick = { onAssignTeam(inspectedCall.id, team.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SpeedNavy),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("assign_team_${team.id}")
                                ) {
                                    Text("Томилох", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                if (inspectedCall.assignedTeamId != null) {
                    OutlinedButton(
                        onClick = {
                            val tid = inspectedCall.assignedTeamId
                            inspectedCallId = null
                            onJumpToTeamWorkspace(tid)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Аврах багийн дэлгэц рүү очих")
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, count: Int, accent: Color) {
    Surface(
        modifier = Modifier.width(116.dp),
        shape = RoundedCornerShape(16.dp),
        color = SpeedWhite,
        border = BorderStroke(1.dp, SpeedBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineMedium,
                color = SpeedNavy,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.EmergencyCallRecord
import com.example.data.LocationState
import com.example.data.MongoliaLocationPreset
import com.example.data.SpeedDemoData
import com.example.ui.components.MongoliaTacticalMap
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpeedDemoDisclaimerBanner
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatClock
import com.example.ui.components.formatTimeAgo
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedMedicalBlueContainer
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedDark
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedSuccessGreenContainer
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun CitizenHomeScreen(
    userName: String,
    phoneNumber: String,
    location: LocationState,
    myCalls: List<EmergencyCallRecord>,
    unreadNotifications: Int,
    onSosClick: () -> Unit,
    onOpenMyCalls: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onRequestGps: () -> Unit,
    onConfirmLocation: () -> Unit,
    onApplyPreset: (MongoliaLocationPreset) -> Unit,
    onUpdateManualAddress: (String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showLocationEditor by remember { mutableStateOf(false) }
    var expandedGuideTitle by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onRequestGps() else showLocationEditor = true
    }

    fun triggerGpsFetch() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            onRequestGps()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "sos_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_scale"
    )
    val ringAlpha by pulseTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_alpha"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting & Demo Banner
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Сайн байна уу, $userName",
                            style = MaterialTheme.typography.headlineSmall,
                            color = SpeedNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = phoneNumber,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (location.isConfirmed) SpeedSuccessGreenContainer else Color(0xFFFFF3E0)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (location.isConfirmed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (location.isConfirmed) SpeedSuccessGreen else Color(0xFFEF6C00),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (location.isConfirmed) "Баталгаажсан" else "Шалгаагүй",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (location.isConfirmed) SpeedSuccessGreen else Color(0xFFE65100),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                SpeedDemoDisclaimerBanner()
            }
        }

        // HERO SOS BUTTON — Focal center piece
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SpeedWhite,
                border = BorderStroke(1.dp, SpeedBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ЯАРАЛТАЙ ТУСЛАМЖ",
                        style = MaterialTheme.typography.labelMedium,
                        color = SpeedSosRed,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Тусламж хэрэгтэй үед SOS товч дарна уу",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier.size(204.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(172.dp)
                                .scale(ringScale)
                                .clip(CircleShape)
                                .background(SpeedSosRed.copy(alpha = ringAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .size(182.dp)
                                .clip(CircleShape)
                                .background(SpeedSosRed.copy(alpha = 0.14f))
                        )
                        Box(
                            modifier = Modifier
                                .size(156.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFFEF5350), SpeedSosRed, SpeedSosRedDark)
                                    )
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSosClick()
                                }
                                .testTag("hero_sos_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "SOS",
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                                    color = SpeedWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "ДУУДЛАГА ӨГӨХ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SpeedWhite.copy(alpha = 0.92f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Дармагц 6 төрлийн тусламж сонгох дэлгэц нээгдэнэ",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // SPEED AI Assistant Quick Entry Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenAiAssistant)
                    .testTag("home_open_ai_assistant_card"),
                shape = RoundedCornerShape(18.dp),
                color = SpeedMedicalBlueContainer,
                border = BorderStroke(1.dp, SpeedMedicalBlue.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SpeedMedicalBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "SPEED AI ТУСЛАХ",
                            tint = SpeedWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SPEED AI ТУСЛАХ",
                            style = MaterialTheme.typography.titleMedium,
                            color = SpeedNavy,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Дуу хоолой, зураг, видео, зурагт заавраар шуурхай зөвлөгөө авах",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = SpeedMedicalBlue
                    )
                }
            }
        }

        // Location Confirmation Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SpeedWhite,
                border = BorderStroke(1.dp, SpeedBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                tint = SpeedMedicalBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Одоогийн байршил",
                                style = MaterialTheme.typography.titleMedium,
                                color = SpeedNavy
                            )
                        }
                        Text(
                            text = "±${location.accuracyMeters.toInt()} м",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpeedMedicalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    MongoliaTacticalMap(
                        height = 152.dp,
                        focusLatitude = location.latitude,
                        focusLongitude = location.longitude,
                        accuracyMeters = location.accuracyMeters,
                        titleOverlay = if (location.isUsingGps) "GPS идэвхтэй" else "Гараар / Жишиг байршил"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = location.addressMn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpeedNavy,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${location.statusMessageMn} · Шинэчилсэн: ${formatClock(location.lastUpdatedMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { triggerGpsFetch() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gps_refresh_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (location.isFetching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GPS авах")
                        }
                        OutlinedButton(
                            onClick = { showLocationEditor = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_location_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.EditLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Засах")
                        }
                    }

                    if (!location.isConfirmed) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onConfirmLocation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_location_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SpeedSuccessGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Байршлаа баталгаажуулах")
                        }
                    }
                }
            }
        }

        // Quick Stats Row (My Calls & Notifications)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenMyCalls)
                        .testTag("open_my_calls_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = SpeedWhite,
                    border = BorderStroke(1.dp, SpeedBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SpeedMedicalBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = SpeedMedicalBlue)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${myCalls.size}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SpeedNavy
                            )
                            Text("Миний дуудлага", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenMyCalls),
                    shape = RoundedCornerShape(16.dp),
                    color = SpeedWhite,
                    border = BorderStroke(1.dp, SpeedBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SpeedSosRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = SpeedSosRed)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "$unreadNotifications",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SpeedNavy
                            )
                            Text("Шинэ мэдэгдэл", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        // Latest call preview
        if (myCalls.isNotEmpty()) {
            item {
                val latest = myCalls.first()
                SectionHeader(
                    title = "Сүүлийн дуудлага",
                    actionLabel = "Бүгдийг үзэх",
                    onActionClick = onOpenMyCalls
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenMyCalls),
                    shape = RoundedCornerShape(16.dp),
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
                                text = latest.id,
                                style = MaterialTheme.typography.labelSmall,
                                color = SpeedNavy,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(latest.status)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = latest.category.titleMn,
                            style = MaterialTheme.typography.titleMedium,
                            color = latest.category.color
                        )
                        Text(
                            text = latest.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${latest.address} · ${formatTimeAgo(latest.createdAtMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Nearby emergency centers
        item {
            SectionHeader(title = "Ойр орчмын тусламжийн төвүүд")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(SpeedDemoData.nearbySupportCenters) { center ->
                    Surface(
                        modifier = Modifier.width(220.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = center.category.icon,
                                    contentDescription = null,
                                    tint = center.category.color,
                                    modifier = Modifier.size(20.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = center.category.containerColor
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.PhoneInTalk,
                                            contentDescription = null,
                                            tint = center.category.color,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = center.phone,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = center.category.color,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = center.nameMn,
                                style = MaterialTheme.typography.titleSmall,
                                color = SpeedNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${center.addressMn} · ${center.distanceKm} км",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Emergency Guides (Accordion)
        item {
            SectionHeader(title = "Яаралтай тусламжийн заавар")
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedDemoData.emergencyGuides.forEach { guide ->
                    val expanded = expandedGuideTitle == guide.titleMn
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                expandedGuideTitle = if (expanded) null else guide.titleMn
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = SpeedWhite,
                        border = BorderStroke(1.dp, SpeedBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = guide.category.icon,
                                    contentDescription = null,
                                    tint = guide.category.color,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = guide.titleMn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SpeedNavy,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = TextSecondary
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    HorizontalDivider(color = SpeedDivider)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    guide.stepsMn.forEachIndexed { idx, step ->
                                        Text(
                                            text = "${idx + 1}. $step",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showLocationEditor) {
        LocationEditDialog(
            currentAddress = location.addressMn,
            onDismiss = { showLocationEditor = false },
            onSelectPreset = { preset ->
                onApplyPreset(preset)
                showLocationEditor = false
            },
            onSaveAddress = { addr ->
                onUpdateManualAddress(addr)
                showLocationEditor = false
            }
        )
    }
}

@Composable
private fun LocationEditDialog(
    currentAddress: String,
    onDismiss: () -> Unit,
    onSelectPreset: (MongoliaLocationPreset) -> Unit,
    onSaveAddress: (String) -> Unit
) {
    var addressText by remember { mutableStateOf(currentAddress) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Байршил гараар оруулах / засах") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = addressText,
                    onValueChange = { addressText = it },
                    label = { Text("Дэлгэрэнгүй хаяг") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Монгол Улсын жишиг байршлуудаас сонгох:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(SpeedDemoData.mongoliaPresets) { preset ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPreset(preset) },
                            color = Color(0xFFF4F6F8)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = preset.nameMn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SpeedNavy
                                )
                                Text(
                                    text = preset.regionMn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveAddress(addressText.ifBlank { currentAddress }) },
                colors = ButtonDefaults.buttonColors(containerColor = SpeedNavy)
            ) {
                Text("Хадгалах")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Хаах")
            }
        }
    )
}

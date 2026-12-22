package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CallPriority
import com.example.data.CallStatus
import com.example.data.EmergencyCallRecord
import com.example.data.RescueTeam
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedBrandOrange
import com.example.ui.theme.SpeedBrandOrangeContainer
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTimeAgo(millis: Long): String {
    val diffSec = ((System.currentTimeMillis() - millis) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> "Саяхан"
        diffSec < 3600 -> "${diffSec / 60} мин өмнө"
        diffSec < 86400 -> "${diffSec / 3600} цаг өмнө"
        else -> SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(Date(millis))
    }
}

fun formatClock(millis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))

@Composable
fun SpeedLogoMark(size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.speed_logo_mark),
        contentDescription = "SPEED лого",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun SpeedDemoDisclaimerBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SpeedBrandOrangeContainer,
        border = androidx.compose.foundation.BorderStroke(1.dp, SpeedBrandOrange.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Demo анхааруулга",
                tint = SpeedBrandOrange,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "DEMO ГОРИМ: Энэхүү SOS дуудлага нь бодит аврах ажиллагаа эхлүүлэхгүй. Бодит аюулын үед 101, 102, 103, 105 руу шууд залгана уу.",
                style = MaterialTheme.typography.bodySmall,
                color = SpeedNavy,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun StatusBadge(status: CallStatus, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(status.containerColor)
            .border(1.dp, status.color.copy(alpha = 0.25f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.labelMn,
            style = MaterialTheme.typography.labelMedium,
            color = status.color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PriorityBadge(priority: CallPriority, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(priority.color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(priority.color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = priority.labelMn,
            style = MaterialTheme.typography.labelSmall,
            color = priority.color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EscalationAlertChip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(SpeedSosRed)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = SpeedWhite,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "ХУГАЦАА ХЭТЭРСЭН",
            style = MaterialTheme.typography.labelSmall,
            color = SpeedWhite,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Interactive stylized geographic radar map of Mongolia / Ulaanbaatar rendering
 * live call pins, rescue team positions, accuracy radius, and dispatch route line.
 */
@Composable
fun MongoliaTacticalMap(
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    focusLatitude: Double = 47.9188,
    focusLongitude: Double = 106.9177,
    accuracyMeters: Float = 15f,
    calls: List<EmergencyCallRecord> = emptyList(),
    teams: List<RescueTeam> = emptyList(),
    routeFromTeam: RescueTeam? = null,
    routeToCall: EmergencyCallRecord? = null,
    titleOverlay: String = "Улаанбаатар · Монгол Улс",
    onMarkerClick: ((EmergencyCallRecord) -> Unit)? = null
) {
    // Auto-frame UB or nationwide depending on spread of points
    val lats = buildList {
        add(focusLatitude)
        calls.forEach { add(it.latitude) }
        teams.forEach { add(it.latitude) }
    }
    val lons = buildList {
        add(focusLongitude)
        calls.forEach { add(it.longitude) }
        teams.forEach { add(it.longitude) }
    }
    val latSpan = ((lats.maxOrNull() ?: 48.0) - (lats.minOrNull() ?: 47.8)).coerceAtLeast(0.08)
    val lonSpan = ((lons.maxOrNull() ?: 107.0) - (lons.minOrNull() ?: 106.8)).coerceAtLeast(0.12)
    val minLat = (lats.minOrNull() ?: 47.85) - latSpan * 0.18
    val maxLat = (lats.maxOrNull() ?: 47.99) + latSpan * 0.18
    val minLon = (lons.minOrNull() ?: 106.82) - lonSpan * 0.18
    val maxLon = (lons.maxOrNull() ?: 107.02) + lonSpan * 0.18

    fun project(lat: Double, lon: Double, w: Float, h: Float): Offset {
        val x = ((lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.06f, 0.94f) * w
        val y = (1f - ((lat - minLat) / (maxLat - minLat)).toFloat()).coerceIn(0.1f, 0.9f) * h
        return Offset(x, y)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFEAF1F8), Color(0xFFDCE7F2))
                )
            )
            .border(1.dp, SpeedBorder, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle topographic grid
            val step = 36.dp.toPx()
            var gx = 0f
            while (gx < w) {
                drawLine(Color(0xFFBACADF).copy(alpha = 0.45f), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += step
            }
            var gy = 0f
            while (gy < h) {
                drawLine(Color(0xFFBACADF).copy(alpha = 0.45f), Offset(0f, gy), Offset(w, gy), 1f)
                gy += step
            }

            // Stylized Tuul river / highway contours for visual richness
            val riverPath = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.3f, h * 0.58f, w * 0.65f, h * 0.80f, w, h * 0.62f)
            }
            drawPath(
                riverPath,
                color = SpeedMedicalBlue.copy(alpha = 0.22f),
                style = Stroke(width = 8.dp.toPx())
            )
            val avenuePath = Path().apply {
                moveTo(0f, h * 0.44f)
                cubicTo(w * 0.35f, h * 0.48f, w * 0.65f, h * 0.38f, w, h * 0.42f)
            }
            drawPath(
                avenuePath,
                color = Color.White.copy(alpha = 0.85f),
                style = Stroke(width = 5.dp.toPx())
            )

            // Active dispatch route line
            if (routeFromTeam != null && routeToCall != null) {
                val p1 = project(routeFromTeam.latitude, routeFromTeam.longitude, w, h)
                val p2 = project(routeToCall.latitude, routeToCall.longitude, w, h)
                drawLine(
                    color = SpeedMedicalBlue,
                    start = p1,
                    end = p2,
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            // Focus location accuracy ring (user GPS)
            if (calls.isEmpty() && routeToCall == null) {
                val fp = project(focusLatitude, focusLongitude, w, h)
                val radiusPx = (accuracyMeters.coerceIn(8f, 120f) / 120f) * 52.dp.toPx() + 18.dp.toPx()
                drawCircle(
                    color = SpeedMedicalBlue.copy(alpha = 0.16f),
                    radius = radiusPx,
                    center = fp
                )
                drawCircle(
                    color = SpeedMedicalBlue.copy(alpha = 0.45f),
                    radius = radiusPx,
                    center = fp,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(color = Color.White, radius = 9.dp.toPx(), center = fp)
                drawCircle(color = SpeedMedicalBlue, radius = 6.dp.toPx(), center = fp)
            }

            // Rescue team markers (green diamonds/circles)
            teams.forEach { team ->
                val p = project(team.latitude, team.longitude, w, h)
                val dotColor = if (team.available) SpeedSuccessGreen else SpeedNavy
                drawCircle(color = Color.White, radius = 7.dp.toPx(), center = p)
                drawCircle(color = dotColor, radius = 4.5.dp.toPx(), center = p)
            }

            // Emergency call pins
            calls.forEach { call ->
                val p = project(call.latitude, call.longitude, w, h)
                val pulseColor = if (call.status == CallStatus.RESOLVED) SpeedSuccessGreen else call.category.color
                drawCircle(color = pulseColor.copy(alpha = 0.22f), radius = 14.dp.toPx(), center = p)
                drawCircle(color = Color.White, radius = 8.dp.toPx(), center = p)
                drawCircle(color = pulseColor, radius = 5.5.dp.toPx(), center = p)
            }
        }

        // Top-left map label
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(8.dp),
            color = SpeedNavy.copy(alpha = 0.88f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = SpeedBrandOrange,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = titleOverlay,
                    style = MaterialTheme.typography.labelSmall,
                    color = SpeedWhite
                )
            }
        }

        // Bottom-right coordinate pill
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            shape = RoundedCornerShape(8.dp),
            color = SpeedWhite.copy(alpha = 0.94f),
            border = androidx.compose.foundation.BorderStroke(1.dp, SpeedBorder)
        ) {
            Text(
                text = String.format(Locale.US, "%.4f°N, %.4f°E", focusLatitude, focusLongitude),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Bottom-left quick legend when showing calls/teams
        if (calls.isNotEmpty() || teams.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .then(
                        if (onMarkerClick != null && calls.isNotEmpty()) {
                            Modifier.clickable { onMarkerClick(calls.first()) }
                        } else Modifier
                    ),
                shape = RoundedCornerShape(8.dp),
                color = SpeedWhite.copy(alpha = 0.94f),
                border = androidx.compose.foundation.BorderStroke(1.dp, SpeedBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(SpeedSosRed, "SOS (${calls.size})")
                    LegendDot(SpeedSuccessGreen, "Баг (${teams.size})")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = SpeedNavy
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = SpeedMedicalBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun InfoKeyValueRow(label: String, value: String, valueColor: Color = SpeedNavy) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

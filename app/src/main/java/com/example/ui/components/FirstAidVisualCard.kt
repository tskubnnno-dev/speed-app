package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FirstAidVisualGuide
import com.example.ui.theme.SpeedBorder
import com.example.ui.theme.SpeedDivider
import com.example.ui.theme.SpeedMedicalBlue
import com.example.ui.theme.SpeedMedicalBlueContainer
import com.example.ui.theme.SpeedNavy
import com.example.ui.theme.SpeedSosRed
import com.example.ui.theme.SpeedSosRedContainer
import com.example.ui.theme.SpeedSuccessGreen
import com.example.ui.theme.SpeedWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun FirstAidVisualCard(
    guide: FirstAidVisualGuide,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SpeedWhite,
        border = BorderStroke(1.dp, SpeedMedicalBlue.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // 1. Үйлдлийн нэр
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MedicalServices,
                    contentDescription = null,
                    tint = SpeedMedicalBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = guide.titleMn,
                    style = MaterialTheme.typography.titleSmall,
                    color = SpeedNavy,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Тохирох дүрслэл
            Image(
                painter = painterResource(id = guide.drawableRes),
                contentDescription = guide.titleMn,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF4F6F8))
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Хийх дараалал
            Text(
                text = "Хийх дараалал:",
                style = MaterialTheme.typography.labelMedium,
                color = SpeedSuccessGreen,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            guide.stepsMn.forEachIndexed { idx, step ->
                Text(
                    text = "${idx + 1}. $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpeedNavy,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Болгоомжлох зүйл
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SpeedSosRedContainer,
                border = BorderStroke(1.dp, SpeedSosRed.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = SpeedSosRed,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Болгоомжлох зүйл:",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpeedSosRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = guide.warningMn,
                            style = MaterialTheme.typography.bodySmall,
                            color = SpeedNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 5. Мэргэжлийн тусламж авах нөхцөл
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SpeedMedicalBlueContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(9.dp)) {
                    Text(
                        text = "Мэргэжлийн тусламж авах нөхцөл:",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpeedMedicalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = guide.whenToCallProMn,
                        style = MaterialTheme.typography.bodySmall,
                        color = SpeedNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = SpeedDivider)
            Spacer(modifier = Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = guide.sourceLabelMn,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

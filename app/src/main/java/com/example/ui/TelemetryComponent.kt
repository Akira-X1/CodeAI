package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Download
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.TelemetryState
import com.example.ui.theme.*

@Composable
fun LiveTelemetryDashboard(
    telemetryState: TelemetryState,
    totalRamGb: Double,
    hardwareChip: String,
    onExportLogsClick: () -> Unit = {}
) {
    var npuHistory by remember { mutableStateOf(List(30) { 0f }) }
    var ramHistory by remember { mutableStateOf(List(30) { 0f }) }
    
    LaunchedEffect(telemetryState.npuLoad, telemetryState.ramUsed) {
        npuHistory = (npuHistory.drop(1) + telemetryState.npuLoad)
        ramHistory = (ramHistory.drop(1) + telemetryState.ramUsed)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainer)
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "System Health",
                    tint = CyberLime,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "ESTADÍSTICAS DE TELEMETRÍA EN VIVO",
                    style = labelCapsStyle.copy(color = OnSurfaceWhite)
                )
            }
        }
        
        // General counts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "ARCHIVOS: ${telemetryState.fileCount}", style = labelCapsStyle.copy(color = OnSurfaceMuted))
                Text(text = "MODELOS: ${telemetryState.modelCount}", style = labelCapsStyle.copy(color = OnSurfaceMuted))
            }
            
            // Active chips tag
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0x1AC3F400))
                    .border(1.dp, Color(0x33C3F400), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(SecurityGreen)
                )
                Text(
                    text = "$hardwareChip ACTIVO",
                    style = labelCapsStyle.copy(fontSize = 8.sp, color = CyberLime)
                )
            }
        }

        val cyberLimeColor = CyberLime
        val electricBlueColor = ElectricBlue

        // Live charts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "CARGA NPU", style = labelCapsStyle.copy(color = OnSurfaceMuted))
                    Text(text = "${String.format("%.1f", telemetryState.npuLoad)}%", style = Typography.bodyLarge.copy(color = cyberLimeColor, fontWeight = FontWeight.Bold))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .drawBehind {
                            val maxVal = 100f
                            val path = Path()
                            val widthPerStep = size.width / (npuHistory.size - 1)
                            npuHistory.forEachIndexed { index, value ->
                                val x = index * widthPerStep
                                val y = size.height - (value / maxVal * size.height)
                                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = cyberLimeColor, style = Stroke(width = 2.dp.toPx()))
                        }
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "RAM LOCAL", style = labelCapsStyle.copy(color = OnSurfaceMuted))
                    Text(text = "${String.format("%.1f", telemetryState.ramUsed)}GB / ${String.format("%.1f", totalRamGb)}GB", style = Typography.bodyLarge.copy(color = electricBlueColor, fontWeight = FontWeight.Bold))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .drawBehind {
                            val maxVal = totalRamGb.toFloat()
                            val path = Path()
                            val widthPerStep = size.width / (ramHistory.size - 1)
                            ramHistory.forEachIndexed { index, value ->
                                val x = index * widthPerStep
                                val y = size.height - ((value / maxVal) * size.height)
                                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = electricBlueColor, style = Stroke(width = 2.dp.toPx()))
                        }
                )
            }
        }

        // Active models highlight box
        val activeModel = telemetryState.activeModelName
        if (activeModel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DeepBlack)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "Active Model",
                    tint = ElectricBlue,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = "MOTOR LLM ACTIVO",
                        style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 9.sp)
                    )
                    Text(
                        text = "$activeModel (NPU Local)",
                        style = Typography.bodyMedium.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

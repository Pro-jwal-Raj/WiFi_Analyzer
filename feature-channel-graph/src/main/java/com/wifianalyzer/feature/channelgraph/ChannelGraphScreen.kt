package com.wifianalyzer.feature.channelgraph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wifianalyzer.core.model.AccessPoint
import com.wifianalyzer.core.model.WifiBand
import com.wifianalyzer.core.wifi.ChannelUtil
import kotlin.math.exp
import kotlin.math.pow

private val graphColors = listOf(
    Color(0xFF2196F3), Color(0xFFF44336), Color(0xFF4CAF50), Color(0xFFFF9800),
    Color(0xFF9C27B0), Color(0xFF00BCD4), Color(0xFFE91E63), Color(0xFF8BC34A),
    Color(0xFFFF5722), Color(0xFF3F51B5), Color(0xFF009688), Color(0xFFCDDC39),
    Color(0xFF795548), Color(0xFF607D8B), Color(0xFFFFC107), Color(0xFF673AB7)
)

@Composable
fun ChannelGraphScreen(
    viewModel: ChannelGraphViewModel = hiltViewModel()
) {
    val scanResults by viewModel.scanResults.collectAsStateWithLifecycle()
    val selectedBand by viewModel.selectedBand.collectAsStateWithLifecycle()
    val selectedAp by viewModel.selectedAp.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.startScanning()
    }

    val bandAps = viewModel.getAccessPointsForBand(scanResults, selectedBand)

    Column(modifier = Modifier.fillMaxSize()) {
        // Band selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WifiBand.entries.forEach { band ->
                FilterChip(
                    selected = selectedBand == band,
                    onClick = { viewModel.setSelectedBand(band) },
                    label = { Text(band.label, fontSize = 12.sp) }
                )
            }
        }

        // Channel Graph
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(300.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (bandAps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No networks on ${selectedBand.label}")
                }
            } else {
                ChannelGraphCanvas(
                    accessPoints = bandAps,
                    band = selectedBand,
                    selectedAp = selectedAp,
                    onApSelected = { viewModel.setSelectedAp(it) }
                )
            }
        }

        // Selected AP info
        selectedAp?.let { ap ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = ap.ssid.ifBlank { "[Hidden]" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${ap.rssi} dBm • Ch ${ap.channel} • ${ap.bandwidth}MHz • ${ap.wifiGeneration.label}")
                    Text(ap.bssid, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Legend
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxSize()
            ) {
                Text("Networks (${bandAps.size})", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                bandAps.forEachIndexed { index, ap ->
                    if (index < 12) {
                        Row(
                            modifier = Modifier.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Canvas(modifier = Modifier.size(10.dp)) {
                                drawCircle(graphColors[index % graphColors.size])
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${ap.ssid.ifBlank { "[Hidden]" }} (${ap.rssi}dBm, Ch${ap.channel})",
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (bandAps.size > 12) {
                    Text("+ ${bandAps.size - 12} more", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun ChannelGraphCanvas(
    accessPoints: List<AccessPoint>,
    band: WifiBand,
    selectedAp: AccessPoint?,
    onApSelected: (AccessPoint?) -> Unit
) {
    val density = LocalDensity.current
    val channels = ChannelUtil.getChannelsForBand(band)
    val minChannel = channels.first()
    val maxChannel = channels.last()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp, bottom = 32.dp, start = 40.dp, end = 16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(accessPoints) {
                    detectTapGestures { offset ->
                        val channelRange = maxChannel - minChannel
                        val tappedChannel = minChannel + ((offset.x / size.width) * channelRange).toInt()
                        val closest = accessPoints.minByOrNull {
                            kotlin.math.abs(it.channel - tappedChannel)
                        }
                        onApSelected(if (closest == selectedAp) null else closest)
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val channelRange = (maxChannel - minChannel).coerceAtLeast(1)

            // Draw grid
            drawGrid(channels, minChannel, channelRange, width, height)

            // Draw bell curves for each AP
            accessPoints.forEachIndexed { index, ap ->
                val color = graphColors[index % graphColors.size]
                val isSelected = ap == selectedAp
                drawBellCurve(
                    ap = ap,
                    color = color,
                    minChannel = minChannel,
                    channelRange = channelRange,
                    width = width,
                    height = height,
                    isSelected = isSelected
                )
            }
        }
    }
}

private fun DrawScope.drawGrid(
    channels: List<Int>,
    minChannel: Int,
    channelRange: Int,
    width: Float,
    height: Float
) {
    val gridColor = Color.Gray.copy(alpha = 0.2f)
    val textPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.GRAY
        textSize = 24f
        textAlign = android.graphics.Paint.Align.CENTER
    }

    // Horizontal RSSI lines
    val rssiLevels = listOf(-30, -50, -70, -90)
    rssiLevels.forEach { rssi ->
        val y = rssiToY(rssi, height)
        drawLine(gridColor, Offset(0f, y), Offset(width, y), strokeWidth = 1f)
        drawContext.canvas.nativeCanvas.drawText(
            "$rssi",
            -30f,
            y + 8f,
            textPaint
        )
    }

    // Vertical channel lines
    val step = when {
        channels.size <= 14 -> 1
        channels.size <= 50 -> 4
        else -> 8
    }
    channels.forEachIndexed { _, ch ->
        if ((ch - minChannel) % step == 0 || ch == channels.last()) {
            val x = ((ch - minChannel).toFloat() / channelRange) * width
            drawLine(gridColor, Offset(x, 0f), Offset(x, height), strokeWidth = 1f)
            drawContext.canvas.nativeCanvas.drawText(
                "$ch",
                x,
                height + 28f,
                textPaint
            )
        }
    }
}

private fun DrawScope.drawBellCurve(
    ap: AccessPoint,
    color: Color,
    minChannel: Int,
    channelRange: Int,
    width: Float,
    height: Float,
    isSelected: Boolean
) {
    val centerX = ((ap.channel - minChannel).toFloat() / channelRange) * width
    val peakY = rssiToY(ap.rssi, height)
    val bandwidthChannels = ap.bandwidth / 5f // approximate channel spread
    val sigma = (bandwidthChannels / channelRange) * width / 2.5f

    val path = Path()
    val steps = 100
    val startX = (centerX - sigma * 3).coerceAtLeast(0f)
    val endX = (centerX + sigma * 3).coerceAtMost(width)
    val stepSize = (endX - startX) / steps

    for (i in 0..steps) {
        val x = startX + i * stepSize
        val distFromCenter = x - centerX
        val gaussianValue = exp(-(distFromCenter.toDouble().pow(2)) / (2 * sigma.toDouble().pow(2)))
        val y = height - (height - peakY) * gaussianValue.toFloat()

        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }

    // Fill with transparency
    val fillPath = Path().apply {
        addPath(path)
        lineTo(endX, height)
        lineTo(startX, height)
        close()
    }
    drawPath(fillPath, color.copy(alpha = if (isSelected) 0.3f else 0.1f))
    drawPath(path, color, style = Stroke(width = if (isSelected) 4f else 2f))

    // Draw peak marker
    drawCircle(color, radius = if (isSelected) 6f else 4f, center = Offset(centerX, peakY))
}

private fun rssiToY(rssi: Int, height: Float): Float {
    val minRssi = -100f
    val maxRssi = -20f
    val normalized = (rssi - minRssi) / (maxRssi - minRssi)
    return height * (1f - normalized)
}

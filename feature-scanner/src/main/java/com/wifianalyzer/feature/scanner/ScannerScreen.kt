package com.wifianalyzer.feature.scanner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wifianalyzer.core.model.AccessPoint
import com.wifianalyzer.core.model.SecurityType
import com.wifianalyzer.core.wifi.SignalUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel = hiltViewModel()
) {
    val scanResults by viewModel.scanResults.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val scanError by viewModel.scanError.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()
    val bandFilter by viewModel.bandFilter.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.startScanning()
    }

    val filteredResults = viewModel.getFilteredAndSorted(scanResults)

    Column(modifier = Modifier.fillMaxSize()) {
        // Filter chips
        FilterBar(
            sortMode = sortMode,
            bandFilter = bandFilter,
            onSortChange = viewModel::setSortMode,
            onBandFilterChange = viewModel::setBandFilter
        )

        // Results count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredResults.size} networks found",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isScanning) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4CAF50))
                }
            }
        }

        if (filteredResults.isEmpty() && scanError != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.WifiFind,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(scanError ?: "", style = MaterialTheme.typography.bodyLarge)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = filteredResults, key = { it.bssid }) { ap ->
                    AccessPointCard(ap)
                }
            }
        }
    }
}

@Composable
private fun FilterBar(
    sortMode: SortMode,
    bandFilter: BandFilter,
    onSortChange: (SortMode) -> Unit,
    onBandFilterChange: (BandFilter) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        // Band filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BandFilter.entries.forEach { filter ->
                FilterChip(
                    selected = bandFilter == filter,
                    onClick = { onBandFilterChange(filter) },
                    label = {
                        Text(
                            when (filter) {
                                BandFilter.ALL -> "All"
                                BandFilter.BAND_2_4 -> "2.4G"
                                BandFilter.BAND_5 -> "5G"
                                BandFilter.BAND_6 -> "6G"
                            },
                            fontSize = 12.sp
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // Sort dropdown
            var expanded by remember { mutableStateOf(false) }
            Box {
                AssistChip(
                    onClick = { expanded = true },
                    label = { Text(sortMode.name, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Sort, null, Modifier.size(16.dp)) }
                )
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    SortMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.name) },
                            onClick = { onSortChange(mode); expanded = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccessPointCard(ap: AccessPoint) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Signal indicator
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(getSignalColor(ap.rssi).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${ap.rssi}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = getSignalColor(ap.rssi)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // AP details
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ap.ssid.ifBlank { "[Hidden]" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SecurityBadge(ap.security)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ap.bssid,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailChip("Ch ${ap.channel}")
                    DetailChip(ap.band.label)
                    DetailChip("${ap.bandwidth}MHz")
                    DetailChip(ap.wifiGeneration.label)
                }
            }

            // Distance
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${SignalUtil.rssiToPercent(ap.rssi)}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = formatDistance(ap.distanceMeters),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SecurityBadge(security: SecurityType) {
    val color = when (security) {
        SecurityType.OPEN -> Color(0xFFF44336)
        SecurityType.WEP -> Color(0xFFFF9800)
        SecurityType.WPA -> Color(0xFFFFC107)
        SecurityType.WPA2 -> Color(0xFF4CAF50)
        SecurityType.WPA3 -> Color(0xFF2196F3)
        SecurityType.WPA2_WPA3 -> Color(0xFF4CAF50)
        SecurityType.ENTERPRISE -> Color(0xFF9C27B0)
        SecurityType.UNKNOWN -> Color.Gray
    }
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = security.label,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

@Composable
private fun DetailChip(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun getSignalColor(rssi: Int): Color = when {
    rssi >= -50 -> Color(0xFF4CAF50)
    rssi >= -60 -> Color(0xFF8BC34A)
    rssi >= -70 -> Color(0xFFFFC107)
    rssi >= -80 -> Color(0xFFFF9800)
    else -> Color(0xFFF44336)
}

private fun formatDistance(meters: Double): String = when {
    meters < 1 -> "<1m"
    meters < 10 -> String.format("%.1fm", meters)
    meters < 100 -> String.format("%.0fm", meters)
    else -> ">100m"
}

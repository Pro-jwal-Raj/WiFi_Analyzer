package com.wifianalyzer.feature.scanner

import androidx.lifecycle.ViewModel
import com.wifianalyzer.core.model.AccessPoint
import com.wifianalyzer.core.model.WifiBand
import com.wifianalyzer.core.scanner.WifiScanner
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

enum class SortMode { SIGNAL, NAME, CHANNEL, DISTANCE, SECURITY }
enum class BandFilter { ALL, BAND_2_4, BAND_5, BAND_6 }

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val wifiScanner: WifiScanner
) : ViewModel() {

    val scanResults: StateFlow<List<AccessPoint>> = wifiScanner.scanResults
    val isScanning: StateFlow<Boolean> = wifiScanner.isScanning
    val scanError: StateFlow<String?> = wifiScanner.scanError

    private val _sortMode = MutableStateFlow(SortMode.SIGNAL)
    val sortMode: StateFlow<SortMode> = _sortMode.asStateFlow()

    private val _bandFilter = MutableStateFlow(BandFilter.ALL)
    val bandFilter: StateFlow<BandFilter> = _bandFilter.asStateFlow()

    fun startScanning() = wifiScanner.startContinuousScan()
    fun stopScanning() = wifiScanner.stopScan()
    fun refreshScan() = wifiScanner.triggerManualScan()

    fun setSortMode(mode: SortMode) { _sortMode.value = mode }
    fun setBandFilter(filter: BandFilter) { _bandFilter.value = filter }

    fun getFilteredAndSorted(results: List<AccessPoint>): List<AccessPoint> {
        val filtered = when (_bandFilter.value) {
            BandFilter.ALL -> results
            BandFilter.BAND_2_4 -> results.filter { it.band == WifiBand.BAND_2_4_GHZ }
            BandFilter.BAND_5 -> results.filter { it.band == WifiBand.BAND_5_GHZ }
            BandFilter.BAND_6 -> results.filter { it.band == WifiBand.BAND_6_GHZ }
        }
        return when (_sortMode.value) {
            SortMode.SIGNAL -> filtered.sortedByDescending { it.rssi }
            SortMode.NAME -> filtered.sortedBy { it.ssid.lowercase() }
            SortMode.CHANNEL -> filtered.sortedBy { it.channel }
            SortMode.DISTANCE -> filtered.sortedBy { it.distanceMeters }
            SortMode.SECURITY -> filtered.sortedBy { it.security.label }
        }
    }
}

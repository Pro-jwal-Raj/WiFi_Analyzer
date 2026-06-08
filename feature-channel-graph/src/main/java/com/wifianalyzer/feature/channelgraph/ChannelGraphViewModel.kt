package com.wifianalyzer.feature.channelgraph

import androidx.lifecycle.ViewModel
import com.wifianalyzer.core.model.AccessPoint
import com.wifianalyzer.core.model.WifiBand
import com.wifianalyzer.core.scanner.WifiScanner
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ChannelGraphViewModel @Inject constructor(
    private val wifiScanner: WifiScanner
) : ViewModel() {

    val scanResults: StateFlow<List<AccessPoint>> = wifiScanner.scanResults

    private val _selectedBand = MutableStateFlow(WifiBand.BAND_2_4_GHZ)
    val selectedBand: StateFlow<WifiBand> = _selectedBand.asStateFlow()

    private val _selectedAp = MutableStateFlow<AccessPoint?>(null)
    val selectedAp: StateFlow<AccessPoint?> = _selectedAp.asStateFlow()

    fun setSelectedBand(band: WifiBand) { _selectedBand.value = band }
    fun setSelectedAp(ap: AccessPoint?) { _selectedAp.value = ap }

    fun startScanning() = wifiScanner.startContinuousScan()

    fun getAccessPointsForBand(results: List<AccessPoint>, band: WifiBand): List<AccessPoint> {
        return results.filter { it.band == band }
    }
}

package com.wifianalyzer.feature.dashboard

import androidx.lifecycle.ViewModel
import com.wifianalyzer.core.model.AccessPoint
import com.wifianalyzer.core.model.ConnectedNetwork
import com.wifianalyzer.core.scanner.WifiScanner
import com.wifianalyzer.core.wifi.SignalUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val wifiScanner: WifiScanner
) : ViewModel() {

    val connectedNetwork: StateFlow<ConnectedNetwork?> = wifiScanner.connectedNetwork
    val scanResults: StateFlow<List<AccessPoint>> = wifiScanner.scanResults
    val isScanning: StateFlow<Boolean> = wifiScanner.isScanning

    fun startScanning() = wifiScanner.startContinuousScan()
    fun stopScanning() = wifiScanner.stopScan()

    fun getNetworkHealthScore(network: ConnectedNetwork?): Int {
        if (network == null) return 0
        val signalScore = network.signalPercent
        val speedScore = (network.linkSpeed.coerceAtMost(600) * 100) / 600
        return (signalScore * 0.7 + speedScore * 0.3).toInt()
    }
}

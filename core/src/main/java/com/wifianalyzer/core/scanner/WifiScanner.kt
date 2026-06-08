package com.wifianalyzer.core.scanner

import com.wifianalyzer.core.model.AccessPoint
import com.wifianalyzer.core.model.ConnectedNetwork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WifiScanner {
    val scanResults: StateFlow<List<AccessPoint>>
    val connectedNetwork: StateFlow<ConnectedNetwork?>
    val isScanning: StateFlow<Boolean>
    val scanError: StateFlow<String?>

    fun startContinuousScan()
    fun stopScan()
    fun triggerManualScan()
}

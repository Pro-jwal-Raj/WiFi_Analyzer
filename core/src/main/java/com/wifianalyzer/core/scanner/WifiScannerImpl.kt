package com.wifianalyzer.core.scanner

import android.annotation.SuppressLint
import android.content.Context
import android.net.DhcpInfo
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.wifianalyzer.core.model.*
import com.wifianalyzer.core.wifi.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WifiScannerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : WifiScanner {

    companion object {
        private const val SCAN_INTERVAL_MS = 3000L
    }

    private val wifiManager: WifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    private val handler = Handler(Looper.getMainLooper())

    private val _scanResults = MutableStateFlow<List<AccessPoint>>(emptyList())
    override val scanResults: StateFlow<List<AccessPoint>> = _scanResults.asStateFlow()

    private val _connectedNetwork = MutableStateFlow<ConnectedNetwork?>(null)
    override val connectedNetwork: StateFlow<ConnectedNetwork?> = _connectedNetwork.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    override val scanError: StateFlow<String?> = _scanError.asStateFlow()

    private val scanRunnable = object : Runnable {
        override fun run() {
            if (!_isScanning.value) return
            performScan()
            handler.postDelayed(this, SCAN_INTERVAL_MS)
        }
    }

    override fun startContinuousScan() {
        if (_isScanning.value) return
        _isScanning.value = true
        _scanError.value = null
        handler.post(scanRunnable)
    }

    override fun stopScan() {
        _isScanning.value = false
        handler.removeCallbacks(scanRunnable)
    }

    override fun triggerManualScan() {
        performScan()
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun performScan() {
        if (!wifiManager.isWifiEnabled) {
            _scanError.value = "WiFi is disabled"
            return
        }

        // Best-effort trigger (OS throttles on API 28+)
        wifiManager.startScan()

        // Always read cached results
        val results = wifiManager.scanResults ?: emptyList()
        if (results.isNotEmpty()) {
            _scanError.value = null
            _scanResults.value = results.map { it.toAccessPoint() }
        } else if (_scanResults.value.isEmpty()) {
            _scanError.value = "Scanning for networks…"
        }

        // Update connected network info
        updateConnectedNetwork()
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun updateConnectedNetwork() {
        val wifiInfo: WifiInfo? = wifiManager.connectionInfo
        if (wifiInfo == null || wifiInfo.networkId == -1) {
            _connectedNetwork.value = null
            return
        }

        var ssid = wifiInfo.ssid?.replace("\"", "") ?: ""
        if (ssid == "<unknown ssid>") ssid = "Connected"
        val frequency = wifiInfo.frequency
        val dhcp: DhcpInfo? = wifiManager.dhcpInfo

        _connectedNetwork.value = ConnectedNetwork(
            ssid = ssid,
            bssid = wifiInfo.bssid ?: "",
            rssi = wifiInfo.rssi,
            frequency = frequency,
            channel = ChannelUtil.frequencyToChannel(frequency),
            band = WifiBand.fromFrequency(frequency),
            linkSpeed = wifiInfo.linkSpeed,
            ipAddress = formatIpAddress(dhcp?.ipAddress ?: 0),
            gateway = formatIpAddress(dhcp?.gateway ?: 0),
            dns = formatIpAddress(dhcp?.dns1 ?: 0),
            signalPercent = SignalUtil.rssiToPercent(wifiInfo.rssi),
            networkId = wifiInfo.networkId
        )
    }

    private fun ScanResult.toAccessPoint(): AccessPoint {
        val frequency = this.frequency
        val bandwidth = WifiGenerationDetector.getBandwidth(this)
        val ssid = extractSsid(this)

        return AccessPoint(
            ssid = ssid,
            bssid = this.BSSID ?: "",
            rssi = this.level,
            frequency = frequency,
            channel = ChannelUtil.frequencyToChannel(frequency),
            bandwidth = bandwidth,
            security = SecurityParser.parse(this.capabilities ?: ""),
            capabilities = this.capabilities ?: "",
            wifiGeneration = WifiGenerationDetector.detect(this),
            distanceMeters = SignalUtil.estimateDistance(this.level, frequency),
            band = WifiBand.fromFrequency(frequency)
        )
    }

    @Suppress("DEPRECATION")
    private fun extractSsid(scanResult: ScanResult): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val wifiSsid = scanResult.wifiSsid
            if (wifiSsid != null) {
                val str = wifiSsid.toString()
                if (str.isNotBlank()) return str
            }
        }
        return scanResult.SSID ?: ""
    }

    private fun formatIpAddress(ip: Int): String {
        if (ip == 0) return "N/A"
        return "${ip and 0xFF}.${(ip shr 8) and 0xFF}.${(ip shr 16) and 0xFF}.${(ip shr 24) and 0xFF}"
    }
}

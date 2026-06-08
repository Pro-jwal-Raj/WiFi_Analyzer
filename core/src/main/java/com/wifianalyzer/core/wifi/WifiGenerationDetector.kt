package com.wifianalyzer.core.wifi

import android.net.wifi.ScanResult
import android.os.Build
import com.wifianalyzer.core.model.WifiBand
import com.wifianalyzer.core.model.WifiGeneration

object WifiGenerationDetector {

    fun detect(scanResult: ScanResult): WifiGeneration {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return when (scanResult.wifiStandard) {
                ScanResult.WIFI_STANDARD_11BE -> WifiGeneration.WIFI_7
                ScanResult.WIFI_STANDARD_11AX -> {
                    val band = WifiBand.fromFrequency(scanResult.frequency)
                    if (band == WifiBand.BAND_6_GHZ) WifiGeneration.WIFI_6E else WifiGeneration.WIFI_6
                }
                ScanResult.WIFI_STANDARD_11AC -> WifiGeneration.WIFI_5
                ScanResult.WIFI_STANDARD_11N -> WifiGeneration.WIFI_4
                ScanResult.WIFI_STANDARD_LEGACY -> inferFromCapabilities(scanResult)
                else -> inferFromCapabilities(scanResult)
            }
        }
        return inferFromCapabilities(scanResult)
    }

    private fun inferFromCapabilities(scanResult: ScanResult): WifiGeneration {
        val caps = scanResult.capabilities.uppercase()
        val band = WifiBand.fromFrequency(scanResult.frequency)

        return when {
            caps.contains("BE") -> WifiGeneration.WIFI_7
            caps.contains("AX") || caps.contains("HE") -> {
                if (band == WifiBand.BAND_6_GHZ) WifiGeneration.WIFI_6E else WifiGeneration.WIFI_6
            }
            caps.contains("AC") || caps.contains("VHT") -> WifiGeneration.WIFI_5
            caps.contains("HT") || caps.contains("HTQ") -> WifiGeneration.WIFI_4
            band == WifiBand.BAND_5_GHZ -> WifiGeneration.WIFI_2
            else -> WifiGeneration.WIFI_3
        }
    }

    fun getBandwidth(scanResult: ScanResult): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return when (scanResult.channelWidth) {
                ScanResult.CHANNEL_WIDTH_20MHZ -> 20
                ScanResult.CHANNEL_WIDTH_40MHZ -> 40
                ScanResult.CHANNEL_WIDTH_80MHZ -> 80
                ScanResult.CHANNEL_WIDTH_160MHZ -> 160
                ScanResult.CHANNEL_WIDTH_80MHZ_PLUS_MHZ -> 160
                else -> {
                    if (Build.VERSION.SDK_INT >= 33) {
                        when (scanResult.channelWidth) {
                            6 -> 320 // CHANNEL_WIDTH_320MHZ
                            else -> 20
                        }
                    } else 20
                }
            }
        }
        return 20
    }
}

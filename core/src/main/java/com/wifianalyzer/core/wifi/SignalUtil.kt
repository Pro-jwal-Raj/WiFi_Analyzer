package com.wifianalyzer.core.wifi

import kotlin.math.max
import kotlin.math.min

object SignalUtil {

    private const val MIN_RSSI = -100
    private const val MAX_RSSI = -30

    fun rssiToPercent(rssi: Int): Int {
        val clamped = max(MIN_RSSI, min(MAX_RSSI, rssi))
        return ((clamped - MIN_RSSI) * 100) / (MAX_RSSI - MIN_RSSI)
    }

    fun rssiToLevel(rssi: Int, numLevels: Int = 5): Int {
        if (rssi <= MIN_RSSI) return 0
        if (rssi >= MAX_RSSI) return numLevels - 1
        val range = MAX_RSSI - MIN_RSSI
        return ((rssi - MIN_RSSI) * (numLevels - 1)) / range
    }

    fun getSignalLabel(rssi: Int): String = when {
        rssi >= -50 -> "Excellent"
        rssi >= -60 -> "Good"
        rssi >= -70 -> "Fair"
        rssi >= -80 -> "Weak"
        else -> "Very Weak"
    }

    fun estimateDistance(rssi: Int, frequency: Int, txPower: Int = -40): Double {
        val n = when {
            frequency >= 5925 -> 3.0
            frequency >= 5000 -> 2.8
            else -> 2.5
        }
        val exp = (txPower - rssi) / (10.0 * n)
        return Math.pow(10.0, exp)
    }
}

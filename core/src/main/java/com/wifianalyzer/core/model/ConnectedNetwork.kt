package com.wifianalyzer.core.model

data class ConnectedNetwork(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequency: Int,
    val channel: Int,
    val band: WifiBand,
    val linkSpeed: Int,
    val ipAddress: String,
    val gateway: String,
    val dns: String,
    val signalPercent: Int,
    val networkId: Int
)

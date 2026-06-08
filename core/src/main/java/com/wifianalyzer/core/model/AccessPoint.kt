package com.wifianalyzer.core.model

data class AccessPoint(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequency: Int,
    val channel: Int,
    val bandwidth: Int,
    val security: SecurityType,
    val capabilities: String,
    val wifiGeneration: WifiGeneration,
    val distanceMeters: Double,
    val band: WifiBand,
    val lastSeen: Long = System.currentTimeMillis()
)

enum class WifiBand(val label: String, val frequencyRange: IntRange) {
    BAND_2_4_GHZ("2.4 GHz", 2400..2500),
    BAND_5_GHZ("5 GHz", 5000..5900),
    BAND_6_GHZ("6 GHz", 5925..7125);

    companion object {
        fun fromFrequency(frequency: Int): WifiBand = when {
            frequency in BAND_2_4_GHZ.frequencyRange -> BAND_2_4_GHZ
            frequency in BAND_5_GHZ.frequencyRange -> BAND_5_GHZ
            frequency in BAND_6_GHZ.frequencyRange -> BAND_6_GHZ
            else -> BAND_2_4_GHZ
        }
    }
}

enum class WifiGeneration(val label: String, val standard: String) {
    WIFI_1("WiFi 1", "802.11b"),
    WIFI_2("WiFi 2", "802.11a"),
    WIFI_3("WiFi 3", "802.11g"),
    WIFI_4("WiFi 4", "802.11n"),
    WIFI_5("WiFi 5", "802.11ac"),
    WIFI_6("WiFi 6", "802.11ax"),
    WIFI_6E("WiFi 6E", "802.11ax"),
    WIFI_7("WiFi 7", "802.11be"),
    UNKNOWN("Unknown", "Unknown")
}

enum class SecurityType(val label: String) {
    OPEN("Open"),
    WEP("WEP"),
    WPA("WPA"),
    WPA2("WPA2"),
    WPA3("WPA3"),
    WPA2_WPA3("WPA2/WPA3"),
    ENTERPRISE("Enterprise"),
    UNKNOWN("Unknown")
}

package com.wifianalyzer.core.wifi

import com.wifianalyzer.core.model.SecurityType

object SecurityParser {

    fun parse(capabilities: String): SecurityType {
        val caps = capabilities.uppercase()
        return when {
            caps.contains("WPA3") && caps.contains("WPA2") -> SecurityType.WPA2_WPA3
            caps.contains("WPA3") -> SecurityType.WPA3
            caps.contains("EAP") -> SecurityType.ENTERPRISE
            caps.contains("WPA2") -> SecurityType.WPA2
            caps.contains("WPA") -> SecurityType.WPA
            caps.contains("WEP") -> SecurityType.WEP
            caps.contains("ESS") && !caps.contains("WPA") && !caps.contains("WEP") -> SecurityType.OPEN
            else -> SecurityType.OPEN
        }
    }
}

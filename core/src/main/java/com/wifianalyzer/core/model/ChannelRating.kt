package com.wifianalyzer.core.model

data class ChannelRating(
    val channel: Int,
    val band: WifiBand,
    val score: Int,
    val accessPointCount: Int,
    val interference: Float,
    val classification: ChannelClassification
)

enum class ChannelClassification(val label: String) {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor")
}

data class ChannelRecommendation(
    val channel: Int,
    val band: WifiBand,
    val score: Int,
    val reason: String
)

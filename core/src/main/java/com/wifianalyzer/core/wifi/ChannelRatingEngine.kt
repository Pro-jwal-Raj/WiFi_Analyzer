package com.wifianalyzer.core.wifi

import com.wifianalyzer.core.model.*

object ChannelRatingEngine {

    fun rateChannels(
        accessPoints: List<AccessPoint>,
        band: WifiBand
    ): List<ChannelRating> {
        val channels = ChannelUtil.getChannelsForBand(band)
        return channels.map { channel -> rateChannel(channel, band, accessPoints) }
    }

    fun getRecommendations(
        accessPoints: List<AccessPoint>,
        currentChannel: Int,
        currentBand: WifiBand
    ): List<ChannelRecommendation> {
        val ratings = rateChannels(accessPoints, currentBand)
        return ratings
            .filter { it.channel != currentChannel }
            .sortedByDescending { it.score }
            .take(3)
            .map { rating ->
                ChannelRecommendation(
                    channel = rating.channel,
                    band = rating.band,
                    score = rating.score,
                    reason = "Move to Channel ${rating.channel} (Score: ${rating.score}/100, ${rating.classification.label})"
                )
            }
    }

    private fun rateChannel(
        channel: Int,
        band: WifiBand,
        accessPoints: List<AccessPoint>
    ): ChannelRating {
        val centerFreq = ChannelUtil.channelToFrequency(channel, band)
        var interference = 0f
        var apCount = 0

        for (ap in accessPoints) {
            if (ap.band != band) continue
            val apFreq = ChannelUtil.channelToFrequency(ap.channel, ap.band)
            val overlap = calculateOverlap(centerFreq, 20, apFreq, ap.bandwidth)
            if (overlap > 0) {
                apCount++
                val signalStrength = (ap.rssi + 100f) / 70f
                interference += overlap * signalStrength
            }
        }

        val maxInterference = 10f
        val normalizedInterference = (interference / maxInterference).coerceIn(0f, 1f)
        val score = ((1f - normalizedInterference) * 100).toInt().coerceIn(0, 100)
        val classification = when {
            score >= 80 -> ChannelClassification.EXCELLENT
            score >= 60 -> ChannelClassification.GOOD
            score >= 40 -> ChannelClassification.FAIR
            else -> ChannelClassification.POOR
        }

        return ChannelRating(
            channel = channel,
            band = band,
            score = score,
            accessPointCount = apCount,
            interference = interference,
            classification = classification
        )
    }

    private fun calculateOverlap(
        freq1: Int, bw1: Int,
        freq2: Int, bw2: Int
    ): Float {
        val start1 = freq1 - bw1 / 2
        val end1 = freq1 + bw1 / 2
        val start2 = freq2 - bw2 / 2
        val end2 = freq2 + bw2 / 2
        val overlapStart = maxOf(start1, start2)
        val overlapEnd = minOf(end1, end2)
        if (overlapEnd <= overlapStart) return 0f
        val overlapWidth = overlapEnd - overlapStart
        val minBw = minOf(bw1, bw2)
        return overlapWidth.toFloat() / minBw.toFloat()
    }
}

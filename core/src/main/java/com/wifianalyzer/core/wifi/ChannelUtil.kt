package com.wifianalyzer.core.wifi

import com.wifianalyzer.core.model.WifiBand

object ChannelUtil {

    fun frequencyToChannel(frequency: Int): Int = when {
        frequency in 2412..2472 -> (frequency - 2412) / 5 + 1
        frequency == 2484 -> 14
        frequency in 5170..5825 -> (frequency - 5000) / 5
        frequency in 5955..7115 -> (frequency - 5955) / 5 + 1
        else -> 0
    }

    fun channelToFrequency(channel: Int, band: WifiBand): Int = when (band) {
        WifiBand.BAND_2_4_GHZ -> when {
            channel in 1..13 -> 2412 + (channel - 1) * 5
            channel == 14 -> 2484
            else -> 0
        }
        WifiBand.BAND_5_GHZ -> 5000 + channel * 5
        WifiBand.BAND_6_GHZ -> 5955 + (channel - 1) * 5
    }

    fun getChannelsForBand(band: WifiBand): List<Int> = when (band) {
        WifiBand.BAND_2_4_GHZ -> (1..14).toList()
        WifiBand.BAND_5_GHZ -> listOf(
            36, 40, 44, 48, 52, 56, 60, 64,
            100, 104, 108, 112, 116, 120, 124, 128, 132, 136, 140, 144,
            149, 153, 157, 161, 165, 169, 173, 177
        )
        WifiBand.BAND_6_GHZ -> (1..233 step 4).toList()
    }

    fun getNonOverlappingChannels(band: WifiBand): List<Int> = when (band) {
        WifiBand.BAND_2_4_GHZ -> listOf(1, 6, 11)
        WifiBand.BAND_5_GHZ -> listOf(36, 40, 44, 48, 149, 153, 157, 161, 165)
        WifiBand.BAND_6_GHZ -> (1..233 step 4).toList()
    }

    fun getOverlappingChannels(channel: Int, bandwidth: Int, band: WifiBand): List<Int> {
        val centerFreq = channelToFrequency(channel, band)
        val halfBw = bandwidth / 2
        val allChannels = getChannelsForBand(band)
        return allChannels.filter { ch ->
            val freq = channelToFrequency(ch, band)
            freq in (centerFreq - halfBw)..(centerFreq + halfBw)
        }
    }
}

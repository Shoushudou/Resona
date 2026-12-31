package com.shoushudou.resona.data.service

import com.shoushudou.resona.data.radio.RadioStationMedia
import com.shoushudou.resona.utils.PlaybackSpeedUtils

/**
 * The speed [mediaId] plays at: its own one from [songOverride] (media id, speed), else
 * [defaultSpeed]. A live station always plays at 1x. Its sound arrives in real time, so a faster
 * player runs out of it again and again, and a slower one falls further and further behind.
 */
internal fun playbackSpeedFor(
    mediaId: String?,
    songOverride: Pair<String, Float>?,
    defaultSpeed: Float,
): Float = when {
    RadioStationMedia.isStation(mediaId) -> PlaybackSpeedUtils.DEFAULT_SPEED
    songOverride != null && songOverride.first == mediaId -> songOverride.second
    else -> defaultSpeed
}

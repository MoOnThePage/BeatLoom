package io.github.moonthepage.beatloom.audio

import io.github.moonthepage.beatloom.config.BeatLoomConfig

/**
 * BeatDetector decides "was THAT a beat?". The bass is a beat when it is:
 *   1. clearly above its own recent average (by [sensitivity]),
 *   2. above a minimum level (so noise never counts), and
 *   3. at least BEAT_COOLDOWN seconds after the previous beat.
 */
class BeatDetector {
    private var averageBass = 0.0        // slow-moving average of the raw bass
    private var lastBeatSeconds = -1.0   // when the last beat happened

    /** Feed one raw bass value per frame. Returns true if this frame is a beat. */
    fun update(rawBass: Double, seconds: Double, sensitivity: Double): Boolean {
        // Exponential moving average: 95% old + 5% new.
        averageBass = averageBass * 0.95 + rawBass * 0.05
        val isBeat = rawBass > averageBass * sensitivity &&
                rawBass > BeatLoomConfig.BEAT_MIN_LEVEL &&
                seconds - lastBeatSeconds > BeatLoomConfig.BEAT_COOLDOWN
        if (isBeat) lastBeatSeconds = seconds
        return isBeat
    }

    /** Forget the average (used when the music stops). */
    fun reset() {
        averageBass = 0.0
    }
}

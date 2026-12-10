package io.github.moonthepage.beatloom.audio

import io.github.moonthepage.beatloom.config.BeatLoomConfig
import io.github.moonthepage.beatloom.settings.Settings
import kotlin.math.max

/**
 * MusicReactor turns raw sound into the numbers the picture needs, once per frame:
 *  - smoothed band levels (loud values fall slowly after a beat),
 *  - "music time" (a clock that only runs while music plays, faster on bass hits),
 *  - beat detection.
 *
 * Two versions of the levels are exposed on purpose:
 *  - [smoothBass]/[smoothMid]/[smoothHigh]: used directly by the RENDERER
 *    (zoom pulse, line opacity, line thickness).
 *  - [equationBands]: the same values times the "Beat strength" slider, used by the EQUATIONS.
 */
class MusicReactor {
    private val beatDetector = BeatDetector()

    var smoothBass = 0.0
        private set
    var smoothMid = 0.0
        private set
    var smoothHigh = 0.0
        private set

    /** Advances only while music plays. 0.0 in still mode. */
    var musicTime = 0.0
        private set

    val equationBands = BandLevels()

    /**
     * Call once per frame.
     * @return true if a beat happened this frame.
     */
    fun update(player: MusicPlayer, dt: Double, seconds: Double, s: Settings): Boolean {
        var isBeat = false
        val reading = if (player.isActive) player.readBands(s.gain) else null

        if (reading != null) {
            smoothBass = smooth(smoothBass, reading.bass)
            smoothMid = smooth(smoothMid, reading.mid)
            smoothHigh = smooth(smoothHigh, reading.high)

            // Music time runs up to 3.5x faster on a strong bass hit.
            musicTime += dt * (1.0 + smoothBass * BeatLoomConfig.SPEED_BOOST)

            isBeat = beatDetector.update(reading.bass, seconds, s.beatSensitivity)
        } else {
            // STILL MODE: everything music-driven is forced to rest.
            smoothBass = 0.0
            smoothMid = 0.0
            smoothHigh = 0.0
            musicTime = 0.0
            beatDetector.reset()
        }

        equationBands.set(
            smoothBass * s.beatStrength,
            smoothMid * s.beatStrength,
            smoothHigh * s.beatStrength
        )
        return isBeat
    }

    /** Keeps a loud value for a moment after the beat so it decays smoothly. */
    private fun smooth(old: Double, raw: Double): Double =
        max(raw, old * BeatLoomConfig.RELEASE).coerceIn(0.0, 1.5)
}

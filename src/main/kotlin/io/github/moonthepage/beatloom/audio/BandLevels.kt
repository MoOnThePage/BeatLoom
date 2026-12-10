package io.github.moonthepage.beatloom.audio

/**
 * A READING of the three frequency bands at one moment (immutable snapshot).
 * A `data class` gives us equals/hashCode/toString/copy for free.
 */
data class BandReading(val bass: Double, val mid: Double, val high: Double)

/**
 * The CURRENT loudness of the three bands, as the equations see them.
 * Replaces the old global `ChalkBands` object: now it is a normal class, so it is
 * passed explicitly to the equations (easy to test, no hidden global state).
 * At rest (no music) all values are exactly 0.0.
 */
class BandLevels {
    var bass = 0.0   // kick drum, bass line
        private set
    var mid = 0.0    // voices, guitars, snares
        private set
    var high = 0.0   // hi-hats, cymbals
        private set

    fun set(bass: Double, mid: Double, high: Double) {
        this.bass = bass
        this.mid = mid
        this.high = high
    }
}

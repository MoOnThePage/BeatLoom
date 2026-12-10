package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Butterfly curve: bass scales it, mids slide the second end along the curve. */
object ButterflyEquation : BeatLoomEquation {
    override val name = "Butterfly"
    override val lines = 250
    override val spacing = 0.15
    override val speed = 1.0

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.butterfly(t, 55.0 * (1.0 + bands.bass * 0.3))

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.butterfly(t + 3.0 + bands.mid * 2.0, 55.0 * (1.0 + bands.bass * 0.3))
}

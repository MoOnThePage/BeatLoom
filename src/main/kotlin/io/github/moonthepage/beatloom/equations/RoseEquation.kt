package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Rose curves: mids change the petal count ratio, bass breathes the size. */
object RoseEquation : BeatLoomEquation {
    override val name = "Rose"
    override val lines = 400
    override val spacing = 0.05
    override val speed = 0.4

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.rose(t, 3.0 / 5.0 + bands.mid * 0.15, 320.0 * (0.85 + bands.bass * 0.3))

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.rose(t, 7.0 / 4.0, 320.0 * (0.85 + bands.bass * 0.3))
}

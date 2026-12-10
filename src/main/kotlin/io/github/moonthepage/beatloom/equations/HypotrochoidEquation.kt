package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Hypotrochoid (spirograph inside a ring): bass and mids move the pen distance. */
object HypotrochoidEquation : BeatLoomEquation {
    override val name = "Hypotrochoid"
    override val lines = 400
    override val spacing = 0.05
    override val speed = 0.5

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.hypotrochoid(t, 5.0, 3.0, 5.0 + bands.bass * 1.5, 40.0)

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.hypotrochoid(t, 8.0, 3.0, 4.0 + bands.mid * 1.5, 33.0)
}

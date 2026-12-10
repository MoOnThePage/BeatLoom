package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Epitrochoid (spirograph around a ring): mids and bass move the pen distance. */
object EpitrochoidEquation : BeatLoomEquation {
    override val name = "Epitrochoid"
    override val lines = 400
    override val spacing = 0.05
    override val speed = 0.5

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.epitrochoid(t, 3.0, 1.0, 2.5 + bands.mid * 1.2, 45.0)

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.epitrochoid(t, 5.0, 2.0, 3.0 + bands.bass * 1.0, 28.0)
}

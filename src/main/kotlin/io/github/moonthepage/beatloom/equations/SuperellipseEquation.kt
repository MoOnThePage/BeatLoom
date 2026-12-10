package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Superellipse: the exponent n is pushed by bass (curve A) and mids (curve B). */
object SuperellipseEquation : BeatLoomEquation {
    override val name = "Superellipse"
    override val lines = 300
    override val spacing = 0.04
    override val speed = 0.4

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.superellipse(t, 300.0, 220.0, 4.0 + bands.bass * 2.0)

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.superellipse(t, 300.0, 300.0, 0.7 + bands.mid * 0.5)
}

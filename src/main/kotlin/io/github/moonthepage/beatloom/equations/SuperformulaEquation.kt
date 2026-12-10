package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Superformula: bass morphs the n1 shape exponent (kept above 0.4 on curve B to stay stable). */
object SuperformulaEquation : BeatLoomEquation {
    override val name = "Superformula"
    override val lines = 250
    override val spacing = 0.05
    override val speed = 0.4

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.superformula(t, 5.0, 0.3 + bands.bass * 0.3, 1.7, 1.7, 290.0)

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.superformula(t, 6.0, (1.0 - bands.bass * 0.4).coerceAtLeast(0.4), 1.0, 1.0, 290.0)
}

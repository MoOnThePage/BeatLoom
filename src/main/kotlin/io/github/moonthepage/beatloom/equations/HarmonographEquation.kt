package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves
import kotlin.math.PI

/** Harmonograph (two damped pendulums per axis). Highs/mids slightly detune a frequency. */
object HarmonographEquation : BeatLoomEquation {
    override val name = "Harmonograph"
    override val lines = 300
    override val spacing = 0.02
    override val speed = 1.0

    // Argument order of Curves.harmonograph: (t, a1, f1, p1, d1,  a2, f2, p2, d2)
    override fun curveA(t: Double, bands: BandLevels): Vector2 = Vector2(
        Curves.harmonograph(t, 160.0, 2.0, 0.0, 0.08, 160.0, 3.01 + bands.high * 0.02, 1.0, 0.07),
        Curves.harmonograph(t, 160.0, 3.0, PI / 2, 0.09, 160.0, 2.005, 0.0, 0.06)
    )

    override fun curveB(t: Double, bands: BandLevels): Vector2 = Vector2(
        Curves.harmonograph(t, 160.0, 2.02 + bands.mid * 0.02, 0.5, 0.07, 160.0, 3.0, 0.0, 0.08),
        Curves.harmonograph(t, 160.0, 3.01, 1.0, 0.08, 160.0, 2.0, 2.0, 0.07)
    )
}

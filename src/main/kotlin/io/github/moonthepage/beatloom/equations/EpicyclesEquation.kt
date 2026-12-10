package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves

/** Epicycles (arms on arms): each band lengthens one arm. Terms are (radius to frequency). */
object EpicyclesEquation : BeatLoomEquation {
    override val name = "Epicycles"
    override val lines = 300
    override val spacing = 0.04
    override val speed = 0.5

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.epicycles(
            t,
            listOf(150.0 to 1.0, 90.0 * (1.0 + bands.mid) to -3.0, 60.0 * (1.0 + bands.high) to 5.0)
        )

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.epicycles(
            t,
            listOf(150.0 to 1.0, 90.0 * (1.0 + bands.bass * 0.8) to 4.0, 60.0 to -6.5)
        )
}

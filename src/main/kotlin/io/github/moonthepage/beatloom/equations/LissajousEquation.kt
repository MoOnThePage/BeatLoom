package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels
import io.github.moonthepage.beatloom.math.Curves
import kotlin.math.PI

/** Lissajous: mids bend the frequency, highs shift the phase, bass inflates the size. */
object LissajousEquation : BeatLoomEquation {
    override val name = "Lissajous"
    override val lines = 260
    override val spacing = 0.05
    override val speed = 0.6

    override fun curveA(t: Double, bands: BandLevels): Vector2 =
        Curves.lissajous(t, 3.0 + bands.mid * 0.4, 2.0, PI / 2 + bands.high, 280.0 * (1.0 + bands.bass * 0.25))

    override fun curveB(t: Double, bands: BandLevels): Vector2 =
        Curves.lissajous(t, 5.0, 4.0 + bands.bass * 0.3, 0.0, 280.0 * (1.0 + bands.bass * 0.25))
}

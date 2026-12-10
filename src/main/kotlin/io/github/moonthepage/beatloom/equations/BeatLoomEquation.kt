package io.github.moonthepage.beatloom.equations

import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.audio.BandLevels

/**
 * THE CONTRACT every equation must follow.
 *
 * An equation is drawn as a FAN OF LINES: line number i connects
 *    curveA(t)  to  curveB(t),   where  t = base + i * spacing.
 * Moving `base` over time makes the fan sweep and morph.
 *
 * The renderer only knows this interface, never a concrete equation. So to add a new
 * equation you (1) write a new object implementing it, (2) register it in [EquationType].
 * Nothing else changes.
 */
interface BeatLoomEquation {
    /** Shown in the window title. */
    val name: String

    /** How many lines make up the fan. */
    val lines: Int

    /** Difference in `t` between two neighbouring lines. */
    val spacing: Double

    /** How fast `base` moves per unit of music time. */
    val speed: Double

    /** First end of a line. [bands] are the (scaled) bass/mid/high levels: use them
     *  to make the numbers inside the formula react to the music. */
    fun curveA(t: Double, bands: BandLevels): Vector2

    /** Second end of a line. */
    fun curveB(t: Double, bands: BandLevels): Vector2
}

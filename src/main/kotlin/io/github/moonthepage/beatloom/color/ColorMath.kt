package io.github.moonthepage.beatloom.color

import org.openrndr.color.ColorRGBa
import kotlin.math.abs
import kotlin.math.floor

/** Small pure functions for color math. "Pure" = no state, same input -> same output. */
object ColorMath {

    /** Linear blend between two colors: f = 0 gives [a], f = 1 gives [b]. */
    fun lerp(a: ColorRGBa, b: ColorRGBa, f: Double): ColorRGBa =
        a.copy(
            r = a.r + (b.r - a.r) * f,
            g = a.g + (b.g - a.g) * f,
            b = a.b + (b.b - a.b) * f,
            alpha = 1.0
        )

    /** How far apart two colors are (sum of channel differences).
     *  Used to know when a color glide has finished. */
    fun distance(a: ColorRGBa, b: ColorRGBa): Double =
        abs(a.r - b.r) + abs(a.g - b.g) + abs(a.b - b.b)

    /**
     * Reads a color from [palette] at a CONTINUOUS position.
     *   0.0 = first color, 1.0 = second color, 0.5 = halfway between them.
     * The palette is treated as a RING: after the last color it blends back to the
     * first. That ring is what lets multicolor mode scroll forever.
     */
    fun samplePalette(palette: List<ColorRGBa>, position: Double): ColorRGBa {
        val count = palette.size
        val whole = floor(position)
        val fraction = position - whole
        // floorMod (not %) so NEGATIVE positions still wrap into 0 until count
        val first = Math.floorMod(whole.toInt(), count)
        val second = (first + 1) % count
        return lerp(palette[first], palette[second], fraction)
    }
}

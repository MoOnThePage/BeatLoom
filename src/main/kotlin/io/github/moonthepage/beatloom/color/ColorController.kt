package io.github.moonthepage.beatloom.color

import org.openrndr.color.ColorRGBa
import io.github.moonthepage.beatloom.config.BeatLoomConfig
import kotlin.math.abs
import kotlin.math.exp

/**
 * ColorController owns ALL the color STATE and answers one question per frame:
 * "which color is each slice of the fan right now?"
 *
 * Two kinds of state live here:
 *  - Single-color modes: [currentColor] glides toward the palette entry at [targetColorIndex].
 *  - Multicolor mode: [colorPhase] glides toward [targetPhase] (a position on the palette
 *    ring). Every beat adds 1.0 to the target.
 *
 * It knows nothing about audio or drawing: the app tells it about beats and time.
 */
class ColorController {

    /** The palette, derived from the LineColor enum (so they can never disagree). */
    private val palette: List<ColorRGBa> = LineColor.entries.map { it.color }

    private var targetColorIndex = 0
    private var targetPhase = 0.0

    /** The color actually shown (glides toward the target). */
    var currentColor: ColorRGBa = palette[0]
        private set

    /** Where on the palette ring the multicolor gradient currently starts. */
    var colorPhase = 0.0
        private set

    /** Call once per detected beat. */
    fun onBeat(mode: ColorMode) {
        when (mode) {
            ColorMode.BeatShift -> targetColorIndex = (targetColorIndex + 1) % palette.size
            ColorMode.MultiColor -> targetPhase += 1.0
            ColorMode.Manual -> Unit // manual mode ignores beats
        }
    }

    /**
     * Call once per frame. Moves the shown color a little toward its target.
     * @param dt seconds since the last frame
     */
    fun update(dt: Double, mode: ColorMode, manualColor: LineColor, easeSpeed: Double) {
        // In manual mode the dropdown decides the target color.
        if (mode == ColorMode.Manual) targetColorIndex = manualColor.ordinal

        // Exponential easing: the glide speed does not depend on the frame rate.
        val ease = 1.0 - exp(-dt * easeSpeed)
        currentColor = ColorMath.lerp(currentColor, palette[targetColorIndex], ease)
        colorPhase += (targetPhase - colorPhase) * ease
    }

    /** True while a glide is still travelling (still mode must keep repainting). */
    fun isGliding(mode: ColorMode): Boolean =
        if (mode == ColorMode.MultiColor)
            abs(targetPhase - colorPhase) > 0.002
        else
            ColorMath.distance(currentColor, palette[targetColorIndex]) > 0.002

    /**
     * One color per band of the fan.
     *  - single-color modes: 1 band with [currentColor]
     *  - multicolor: MULTI_COLOR_BANDS bands, each sampled further along the ring.
     *    `span` = how much of the ring is visible: 2 colors -> 1 step, 3 -> 2 steps.
     */
    fun bandColors(mode: ColorMode, colorsAtOnce: Int): List<ColorRGBa> {
        if (mode != ColorMode.MultiColor) return listOf(currentColor)
        val count = BeatLoomConfig.MULTI_COLOR_BANDS
        val span = (colorsAtOnce - 1).toDouble()
        return List(count) { b ->
            ColorMath.samplePalette(palette, colorPhase + (b + 0.5) / count * span)
        }
    }
}

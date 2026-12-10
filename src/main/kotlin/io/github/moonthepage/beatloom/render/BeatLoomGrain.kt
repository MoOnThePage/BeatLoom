package io.github.moonthepage.beatloom.render

import org.openrndr.draw.ColorBuffer
import org.openrndr.draw.colorBuffer
import io.github.moonthepage.beatloom.color.BeatLoomColors
import io.github.moonthepage.beatloom.config.BeatLoomConfig
import kotlin.random.Random

/**
 * The chalk grain: a static texture of random specks, made ONCE.
 * Specks use the BACKGROUND color, so drawn on top they "erode" the chalk
 * like a rough board.
 */
object BeatLoomGrain {

    fun create(width: Int, height: Int): ColorBuffer {
        val grain = colorBuffer(width, height)
        val shadow = grain.shadow // CPU-side copy of the pixels we can write to
        for (y in 0 until height) {
            for (x in 0 until width) {
                val r = Random.nextDouble()
                // Half of the pixels stay clear; the rest get a random strength.
                val alpha = if (r < 0.5) 0.0 else (r - 0.5) * 2.0 * BeatLoomConfig.CHALK_GRAIN_STRENGTH
                shadow[x, y] = BeatLoomColors.BACKGROUND.opacify(alpha)
            }
        }
        shadow.upload() // copy the pixels to the graphics card
        return grain
    }
}

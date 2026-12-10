package io.github.moonthepage.beatloom.color

import org.openrndr.color.ColorRGBa

/**
 * BeatLoom`Colors = the raw palette, each color written ONCE as a hex string.
 * This is the only place you edit to change a color's value.
 * (To add a brand-new selectable color, also add an entry to [LineColor].)
 */
object BeatLoomColors {
    val RED: ColorRGBa = ColorRGBa.fromHex("E4312B")
    val BLACK: ColorRGBa = ColorRGBa.fromHex("000000")
    val WHITE: ColorRGBa = ColorRGBa.fromHex("FFFFFF")
    val GREEN: ColorRGBa = ColorRGBa.fromHex("149954")

    /** The board itself. Black is not a line color (it would be invisible on it). */
    val BACKGROUND: ColorRGBa = BLACK
}

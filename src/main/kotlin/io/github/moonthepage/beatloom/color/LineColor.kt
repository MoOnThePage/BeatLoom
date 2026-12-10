package io.github.moonthepage.beatloom.color

import org.openrndr.color.ColorRGBa

/**
 * The colors a chalk line can take. This enum is BOTH:
 *   1. the GUI dropdown entries (orx-gui builds a dropdown from any enum), and
 *   2. the palette that beat-shift and multicolor modes walk through.
 *
 * Because each entry CARRIES its color, there is no second list to keep in sync
 * (the old code needed a runtime `check` for that). Add a line here and the
 * dropdown and the palette both update. The ORDER of entries = the palette ring order.
 */
enum class LineColor(val color: ColorRGBa) {
    White(BeatLoomColors.WHITE),
    Red(BeatLoomColors.RED),
    Green(BeatLoomColors.GREEN)
}
